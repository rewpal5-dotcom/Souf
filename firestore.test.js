const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write profiles, handles, or following", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").get());
  await assertFails(unauthDb.collection("handles").doc("soutv").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      handle: "soutv",
      displayName: "अनन्या",
      displayNameLower: "अनन्या",
      motto: "सत्यमेव जयते",
      avatarPreset: "main",
      heartCount: 1,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Authenticated user can atomically claim a unique handle and create their profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);
  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("handles").doc("soutv"), {
    ownerUid: ALICE_UID,
    createdAt: past,
  });
  batch.set(aliceDb.collection("users").doc(ALICE_UID), {
    handle: "soutv",
    displayName: "अनन्या",
    displayNameLower: "अनन्या",
    motto: "शान्ताकारं मनः सदैव प्रफुल्लितम्।",
    avatarPreset: "main",
    heartCount: 0,
    createdAt: past,
    updatedAt: past,
  });
  await assertSucceeds(batch.commit());

  // Cross-user cannot hijack Alice's handle or overwrite Alice's profile
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("handles").doc("soutv").set({
      ownerUid: BOB_UID,
      createdAt: past,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      motto: "hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Cannot scrape handle list directly
  await assertFails(bobDb.collection("handles").get());
});

test("Rejects profile creation without atomic handle claim, extra fields, or future timestamp", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      handle: "orphan_handle",
      displayName: "अनन्या",
      displayNameLower: "अनन्या",
      motto: "सत्यम्",
      avatarPreset: "main",
      heartCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Ghost field check
  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("handles").doc("valid_one"), {
    ownerUid: ALICE_UID,
    createdAt: past,
  });
  batch.set(aliceDb.collection("users").doc(ALICE_UID), {
    handle: "valid_one",
    displayName: "अनन्या",
    displayNameLower: "अनन्या",
    motto: "सत्यम्",
    avatarPreset: "main",
    heartCount: 0,
    isAdmin: true,
    createdAt: past,
    updatedAt: past,
  });
  await assertFails(batch.commit());

  // Future timestamp rejected
  const future = new Date(Date.now() + 60000);
  const badBatch = aliceDb.batch();
  badBatch.set(aliceDb.collection("handles").doc("time_bad"), {
    ownerUid: ALICE_UID,
    createdAt: future,
  });
  badBatch.set(aliceDb.collection("users").doc(ALICE_UID), {
    handle: "time_bad",
    displayName: "अनन्या",
    displayNameLower: "अनन्या",
    motto: "सत्यम्",
    avatarPreset: "main",
    heartCount: 0,
    createdAt: future,
    updatedAt: future,
  });
  await assertFails(badBatch.commit());
});

test("Authenticated user can search profiles and manage only their own following list", async () => {
  const past = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("handles").doc("soutv").set({ ownerUid: ALICE_UID, createdAt: past });
    await db.collection("users").doc(ALICE_UID).set({
      handle: "soutv",
      displayName: "अनन्या",
      displayNameLower: "अनन्या",
      motto: "सत्यम्",
      avatarPreset: "main",
      heartCount: 10,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("handles").doc("gargi").set({ ownerUid: BOB_UID, createdAt: past });
    await db.collection("users").doc(BOB_UID).set({
      handle: "gargi",
      displayName: "गार्गी",
      displayNameLower: "गार्गी",
      motto: "ज्ञानम्",
      avatarPreset: "back",
      heartCount: 5,
      createdAt: past,
      updatedAt: past,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Prefix search query succeeds
  await assertSucceeds(
    aliceDb.collection("users").where("handle", ">=", "gar").where("handle", "<=", "gar\uf8ff").get()
  );

  // Alice follows Bob
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("following").doc(BOB_UID).set({
      targetUid: BOB_UID,
      targetHandle: "gargi",
      targetDisplayName: "गार्गी",
      targetAvatarPreset: "back",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Cannot follow self
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("following").doc(ALICE_UID).set({
      targetUid: ALICE_UID,
      targetHandle: "soutv",
      targetDisplayName: "अनन्या",
      targetAvatarPreset: "main",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read or mutate Alice's following list
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("following").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("following").doc(BOB_UID).delete());
});
