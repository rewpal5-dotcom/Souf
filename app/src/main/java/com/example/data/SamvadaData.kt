package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.AvatarButter
import com.example.ui.theme.AvatarLavender
import com.example.ui.theme.AvatarMint
import com.example.ui.theme.AvatarPeach
import com.example.ui.theme.AvatarSand
import com.example.ui.theme.AvatarSky
import com.example.ui.theme.AvatarSlate
import com.example.ui.theme.BirthdaySoftPink
import com.example.ui.theme.ChannelSoftAmber
import com.example.ui.theme.RecommendSoftGold
import com.example.ui.theme.SamvadaInk

object SamvadaData {

    val meName = "अनन्या"
    val meMotto = "शान्ताकारं मनः सदैव प्रफुल्लितम्।"
    val meHeartCount = 377
    val meAvatar = AvatarSource.Photo(R.drawable.img_avatar_main)

    val dailySubhashitam = "विद्या ददाति विनयं विनयाद् याति पात्रताम्।\nपात्रत्वाद्धनमाप्नोति धनाद्धर्मं ततः सुखम्॥"
    val dailySubhashitamSource = "— हितोपदेशः"

    private val avatarMain = AvatarSource.Photo(R.drawable.img_avatar_main)
    private val avatarBack = AvatarSource.Photo(R.drawable.img_aesthetic_lifestyle)
    private val avatarSky = AvatarSource.Photo(R.drawable.img_sky_clouds)
    private val avatarPuppy = AvatarSource.Photo(R.drawable.img_fluffy_puppy)
    private val avatarTower = AvatarSource.Photo(R.drawable.img_heritage_landmark)

    private val avatarA = AvatarSource.Monogram("का", AvatarPeach, Color(0xFF8C2D46))
    private val avatarG = AvatarSource.Monogram("गा", AvatarSky, Color(0xFF1F4E79))
    private val avatarR = AvatarSource.Monogram("रा", AvatarMint, Color(0xFF1E603B))
    private val avatarM = AvatarSource.Monogram("मा", AvatarButter, Color(0xFF7D5A00))
    private val avatarV = AvatarSource.Monogram("वे", AvatarLavender, Color(0xFF4B328A))
    private val avatarD = AvatarSource.Monogram("ध", AvatarSand, Color(0xFF5D462E))
    private val avatarS = AvatarSource.Monogram("स", AvatarSlate, SamvadaInk)

    val updatedFriends = listOf(
        FriendContact("f1", "गार्गी", "यत्र नार्यस्तु पूज्यन्ते...", avatarMain, hasUpdate = true),
        FriendContact("f2", "मैत्रेयी", "ब्रह्मविचारपरायणम्", avatarBack, hasUpdate = true),
        FriendContact("f3", "संवादः", "नूतनश्लोकसंग्रहः", AvatarSource.Monogram("स", Color(0xFFFEE500), SamvadaInk), hasUpdate = true, isAd = true),
        FriendContact("f4", "काव्या", "काव्यशास्त्रविनोदेन कालः", avatarSky, hasUpdate = true),
        FriendContact("f5", "राघवः", "धर्मेण सर्वं सिध्यति", avatarR, hasUpdate = true),
        FriendContact("f6", "वेदाङ्गः", "सत्यमेव जयते", avatarV, hasUpdate = true)
    )

    val birthdayFriend = FriendContact(
        id = "b1",
        name = "चारुदत्तः",
        statusShloka = "अद्य",
        avatar = avatarBack,
        isBirthday = true
    )

    val allFriends = listOf(
        FriendContact("fr1", "राघवः", "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।", avatarR),
        FriendContact("fr2", "गार्गी", "सत्यं वद धर्मं चर।", avatarMain),
        FriendContact("fr3", "काव्या", "नहि ज्ञानेन सदृशं पवित्रमिह विद्यते।", avatarA),
        FriendContact("fr4", "माधवः", "योगः कर्मसु कौशलम्।", avatarM),
        FriendContact("fr5", "वेदाङ्गः", "आत्मनः प्रतिकूलानि परेषां न समाचरेत्।", avatarV),
        FriendContact("fr6", "देवकी", "अहिंसा परमो धर्मः।", avatarD)
    )

    val newsPosts = listOf(
        NewsPost(
            id = "np1",
            authorName = "मैत्रेयी",
            authorAvatar = avatarBack,
            timeAgo = "१ होरा पूर्वम्",
            updateLabel = "रूपरेखानवीकरणम्",
            imageRes = R.drawable.img_aesthetic_lifestyle,
            caption = "मौनं सर्वार्थसाधनम् — शान्तेऽस्मिन् प्रभाते आत्मनः प्रतिबिम्बम्।",
            likeCount = 48
        ),
        NewsPost(
            id = "np2",
            authorName = "गार्गी",
            authorAvatar = avatarMain,
            timeAgo = "६ होरा पूर्वम्",
            updateLabel = "यात्रास्मृतिः",
            imageRes = R.drawable.img_heritage_landmark,
            caption = "दूरदेशे अपि सनातनं सौन्दर्यं मनः प्रसादयति।",
            likeCount = 112
        )
    )

    val initialChatRooms = listOf(
        ChatRoomItem(
            id = "room_group",
            title = "महाविद्यालयमित्राणि",
            memberCount = 3,
            preview = "अहो, श्वः सायं मिलित्वा काव्यगोष्ठीं कुर्मः किम्?",
            timeLabel = "अपराह्णे ३:३०",
            unreadCount = 3,
            avatars = listOf(avatarBack, avatarG, avatarMain),
            messages = listOf(
                ChatMessage(
                    id = "gm1",
                    senderName = "श्वानः दैनिकम्",
                    senderAvatar = null,
                    isMe = true,
                    text = "",
                    timestamp = "मध्याह्ने १२:०३",
                    sharedVideoThumbRes = R.drawable.img_fluffy_puppy,
                    sharedCreator = "क्रीडालु-कौतुकम्",
                    sharedTitle = "हरिततृणेषु धावतः हृष्टस्य श्वापतकस्य विहारः"
                ),
                ChatMessage(
                    id = "gm2",
                    senderName = "अनन्या",
                    senderAvatar = null,
                    isMe = true,
                    text = "अहो अयं श्वापतकः अतीव मनोहरः अस्ति!",
                    timestamp = "मध्याह्ने १२:०३"
                ),
                ChatMessage(
                    id = "gm3",
                    senderName = "उमा",
                    senderAvatar = avatarS,
                    isMe = false,
                    text = "पश्य अस्य चञ्चलकर्णयोः विलासम्!",
                    timestamp = "मध्याह्ने १२:०३"
                ),
                ChatMessage(
                    id = "gm4",
                    senderName = "सुमित्रा",
                    senderAvatar = avatarSky,
                    isMe = false,
                    text = "सत्यमेव परमं प्रीतिकरं दृश्यमिदम्।",
                    timestamp = "मध्याह्ने १२:०३"
                )
            )
        ),
        ChatRoomItem(
            id = "room_gargi",
            title = "गार्गी",
            memberCount = null,
            preview = "तथास्तु सखि, अमूल्योपहाराय भूरिशः धन्यवादः।",
            timeLabel = "अपराह्णे ३:००",
            unreadCount = 1,
            isMuted = true,
            avatars = listOf(avatarMain),
            messages = listOf(
                ChatMessage(
                    id = "ga1",
                    senderName = "गार्गी",
                    senderAvatar = avatarMain,
                    isMe = false,
                    text = "अयि सखि, अद्य त्वया प्रेषितः श्लोकग्रन्थः प्राप्तः।",
                    timestamp = "अपराह्णे २:५५"
                ),
                ChatMessage(
                    id = "ga2",
                    senderName = "अनन्या",
                    senderAvatar = null,
                    isMe = true,
                    text = "सन्तुष्टा भवतु सखि! अध्ययनं शुभं भवतु।",
                    timestamp = "अपराह्णे २:५८"
                ),
                ChatMessage(
                    id = "ga3",
                    senderName = "गार्गी",
                    senderAvatar = avatarMain,
                    isMe = false,
                    text = "तथास्तु सखि, अमूल्योपहाराय भूरिशः धन्यवादः।",
                    timestamp = "अपराह्णे ३:००"
                )
            )
        ),
        ChatRoomItem(
            id = "room_kavya",
            title = "काव्या",
            memberCount = null,
            preview = "चतुर्थद्वारे मिलिष्यावः!",
            timeLabel = "सायं ६:००",
            unreadCount = 0,
            avatars = listOf(avatarA),
            messages = listOf(
                ChatMessage(
                    id = "kv1",
                    senderName = "काव्या",
                    senderAvatar = avatarA,
                    isMe = false,
                    text = "आवयोः संगमः कदा भविष्यति?",
                    timestamp = "सायं ६:००"
                ),
                ChatMessage(
                    id = "kv2",
                    senderName = "अनन्या",
                    senderAvatar = null,
                    isMe = true,
                    text = "त्रयोविंशतितमे दिनाङ्के सायंकाले कथं भविष्यति?",
                    timestamp = "सायं ६:००"
                ),
                ChatMessage(
                    id = "kv3",
                    senderName = "अनन्या",
                    senderAvatar = null,
                    isMe = true,
                    text = "प्रमुखस्थानस्य चतुर्थद्वारे मिलिष्यावः!",
                    timestamp = "सायं ६:००",
                    isEdited = true
                )
            )
        ),
        ChatRoomItem(
            id = "room_run",
            title = "प्रातःभ्रमणमण्डलम्",
            memberCount = 34,
            preview = "नदीतीरे सूर्योदयवेलायां सर्वे समुपस्थिताः भवन्तु।",
            timeLabel = "अपराह्णे २:००",
            unreadCount = 10,
            isOpenChat = true,
            avatars = listOf(avatarTower),
            messages = listOf(
                ChatMessage(
                    id = "rn1",
                    senderName = "माधवः",
                    senderAvatar = avatarM,
                    isMe = false,
                    text = "प्रातः पञ्चवादने नदीतीरे प्राणायामाय मिलितव्यम्।",
                    timestamp = "अपराह्णे २:००"
                )
            )
        ),
        ChatRoomItem(
            id = "room_cats",
            title = "मार्जारसेवकाः",
            memberCount = 4,
            preview = "इदं चित्रम् अतीव हृद्यं वर्तते!",
            timeLabel = "अपराह्णे १:३०",
            unreadCount = 3,
            avatars = listOf(avatarBack, avatarR, avatarMain),
            messages = listOf(
                ChatMessage(
                    id = "ct1",
                    senderName = "राघवः",
                    senderAvatar = avatarR,
                    isMe = false,
                    text = "इदं चित्रम् अतीव हृद्यं वर्तते!",
                    timestamp = "अपराह्णे १:३०"
                )
            )
        ),
        ChatRoomItem(
            id = "room_guru",
            title = "संस्कृताचार्यः",
            memberCount = null,
            preview = "अग्रिमसप्ताहस्य बुधवासरे पाठः सुकरः किम्?",
            timeLabel = "अपराह्णे १:००",
            unreadCount = 2,
            isWork = true,
            avatars = listOf(avatarV),
            messages = listOf(
                ChatMessage(
                    id = "gu1",
                    senderName = "संस्कृताचार्यः",
                    senderAvatar = avatarV,
                    isMe = false,
                    text = "अग्रिमसप्ताहस्य बुधवासरे छन्दःशास्त्रपाठः सुकरः किम्?",
                    timestamp = "अपराह्णे १:००"
                )
            )
        ),
        ChatRoomItem(
            id = "room_books",
            title = "मासिकग्रन्थसभा",
            memberCount = 12,
            preview = "अहमपि प्रसन्नोऽस्मि, कालिदासस्य काव्यं पठामः।",
            timeLabel = "मध्याह्ने १२:३०",
            unreadCount = 2,
            isWork = true,
            avatars = listOf(avatarD),
            messages = listOf(
                ChatMessage(
                    id = "bk1",
                    senderName = "देवकी",
                    senderAvatar = avatarD,
                    isMe = false,
                    text = "अस्मिन् मासे मेघदूतस्य समालोचनां कुर्मः।",
                    timestamp = "मध्याह्ने १२:३०"
                )
            )
        )
    )

    val callTranscript = listOf(
        CallTranscriptLine("t1", false, "नमो नमः, श्रूयते किम्?", 1),
        CallTranscriptLine("t2", true, "आम् गार्गि, किं करोषि सम्प्रति?", 2),
        CallTranscriptLine("t3", false, "कार्यशालायाः गृहं प्रत्यागच्छामि।", 3),
        CallTranscriptLine("t4", false, "आवां अधुना यात्रासङ्कल्पं रचयावः!", 5),
        CallTranscriptLine("t5", true, "सत्यमुक्तम्, तदर्थमेव दूरभाषणं कृतम्।", 6),
        CallTranscriptLine("t6", true, "कः कालः उपयुक्तः? भाद्रपदः किम्?", 8),
        CallTranscriptLine("t7", false, "आश्विनमासः कथं भविष्यति?", 9),
        CallTranscriptLine("t8", true, "उत्सवकालः अपि अस्ति, आश्विनः उत्तमः एव!", 12),
        CallTranscriptLine("t9", false, "तर्हि श्वः सायं मार्गनिर्धारणं करिष्यावः।", 16)
    )

    val callSummaryVerse = "आश्विनमासे शारदीयोत्सवे यात्रासङ्कल्पः निश्चितः।\nश्वः सायंकाले मार्गनिर्धारणं भविष्यति॥"

    val callSummaryPoints = listOf(
        "• उभयोरपि मतेन आश्विनमासः यात्रार्थं श्रेष्ठः कालः।",
        "• श्वः सायंकाले निवासस्थानस्य मार्गस्य च निर्णयः करिष्यते।",
        "• गार्गी कार्यशालायाः प्रत्यागम्य पूर्णं विवरणं प्रेषयिष्यति।"
    )

    val initialShortform = listOf(
        ShortformVideo(
            id = "sf1",
            creatorName = "क्रीडालु-कौतुकम्",
            creatorAvatar = avatarA,
            caption = "हरिततृणेषु धावतः हृष्टस्य श्वापतकस्य विहारः",
            viewsLabel = "दर्शनसंख्या ९.१ सहस्रम्",
            likesLabel = "६०.८ सहस्रम्",
            commentCount = 1342,
            shareCount = 253,
            bookmarkCount = 120,
            imageRes = R.drawable.img_fluffy_puppy
        ),
        ShortformVideo(
            id = "sf2",
            creatorName = "पर्यटकमण्डलम्",
            creatorAvatar = avatarSky,
            caption = "नीलाम्बरतले उच्चैर्विराजमानं विश्वविश्रुतं शिखरम्",
            viewsLabel = "दर्शनसंख्या १४.५ सहस्रम्",
            likesLabel = "२८.४ सहस्रम्",
            commentCount = 618,
            shareCount = 194,
            bookmarkCount = 310,
            imageRes = R.drawable.img_heritage_landmark
        )
    )

    val initialCommunityThreads = listOf(
        CommunityThread(
            id = "th1",
            roomTitle = "यूरोपयात्रा-संलापसभा",
            authorName = "दिगन्तयात्री",
            authorAvatar = avatarTower,
            timeAgo = "३० निमेषाः पूर्वम्",
            dateLabel = "२०२६ संवत्सरः आश्विनमासः २० दिनाङ्कः सोमवासरः",
            categoryTag = "यात्रा",
            isTravelTag = true,
            postText = null,
            imageRes = R.drawable.img_heritage_landmark,
            reactionEmojis = listOf("❤️", "😄"),
            reactionCount = 12,
            commentCount = 24,
            replyPreviewAuthor = "प्रमुदित-पथिकः",
            replyPreviewAvatar = avatarA,
            replyPreviewText = "अहो, अस्मिन् शिखरे सदा कवित्वं स्फुरति! नभोनीलिम्नि अद्भुता शोभा।",
            comments = listOf(
                CommunityComment(
                    id = "c1",
                    authorName = "प्रमुदित-पथिकः",
                    avatar = avatarA,
                    text = "अहो, अस्मिन् शिखरे सदा कवित्वं स्फुरति! नभोनीलिम्नि अद्भुता शोभा। ✨",
                    timestamp = "प्रातः १०:०३"
                ),
                CommunityComment(
                    id = "c2",
                    authorName = "हिमवान्",
                    avatar = avatarSky,
                    text = "केवलं चित्रदर्शनादेव हृदयं प्रस्पन्दते।",
                    timestamp = "प्रातः १०:०३"
                ),
                CommunityComment(
                    id = "c3",
                    authorName = "यात्राप्रियः",
                    avatar = avatarM,
                    text = "अहो, मनोहरं वातावरणम्!",
                    timestamp = "प्रातः १०:०३",
                    followUpText = "नीलगगनस्य अस्य च संयोगः अद्वितीयः शोभते। ☁️"
                ),
                CommunityComment(
                    id = "c4",
                    authorName = "गिरिशः",
                    avatar = avatarR,
                    text = "महत्कौतुकम्! अहं तु केवलं निवासं निश्चितवान्। प्रासादात् अस्य दीप्तिः दृश्यते इति श्रुतम्!",
                    timestamp = "प्रातः १०:०५"
                )
            )
        ),
        CommunityThread(
            id = "th2",
            roomTitle = "अद्यतनं प्रभातवायुः कीदृशः?",
            authorName = "सुमनसः मित्रम्",
            authorAvatar = avatarSky,
            timeAgo = "३० निमेषाः पूर्वम्",
            dateLabel = "२०२६ संवत्सरः आश्विनमासः २० दिनाङ्कः सोमवासरः",
            categoryTag = "दैनिकम्",
            isTravelTag = false,
            postText = "अद्य प्रभाते पवनः पूर्णतया शरत्कालिकः इव भाति। शीतलः पवित्रश्च गन्धः सर्वेषु दिशासु प्रसरति।",
            imageRes = null,
            reactionEmojis = listOf("✔️", "😮"),
            reactionCount = 12,
            commentCount = 16,
            replyPreviewAuthor = "मलयसमीरः",
            replyPreviewAvatar = avatarM,
            replyPreviewText = "सत्यमुक्तम्, अद्यतनः वायुः सर्वथा भिन्नः आनन्ददायकश्च।",
            comments = listOf(
                CommunityComment(
                    id = "c5",
                    authorName = "मलयसमीरः",
                    avatar = avatarM,
                    text = "सत्यमुक्तम्, अद्यतनः वायुः सर्वथा भिन्नः आनन्ददायकश्च।",
                    timestamp = "प्रातः ९:४०"
                )
            )
        )
    )

    val stickersCatalog = listOf(
        StickerGlyph("s1", "🦋", "पतङ्गः", Color(0xFFECEFF1), Color(0xFF90A4AE), StickerCategory.TREND),
        StickerGlyph("s2", "🐱", "मार्जारः", Color(0xFFEEEEEE), Color(0xFF616161), StickerCategory.ANIMALS),
        StickerGlyph("s3", "💗", "हृदयम्", Color(0xFFFCE4EC), Color(0xFFE91E63), StickerCategory.LOVE),
        StickerGlyph("s4", "✨", "तेजः", Color(0xFFF3E5F5), Color(0xFFAB47BC), StickerCategory.DECO),
        StickerGlyph("s5", "🪷", "कमलम्", Color(0xFFFCE4EC), Color(0xFFD81B60), StickerCategory.SEASONAL),
        StickerGlyph("s6", "🐻‍❄️", "भल्लुकः", Color(0xFFF5F5F5), Color(0xFF5D4037), StickerCategory.ANIMALS),
        StickerGlyph("s7", "🧸", "क्रीडनकम्", Color(0xFFEFEBE9), Color(0xFF795548), StickerCategory.TREND),
        StickerGlyph("s8", "🪻", "कुसुमम्", Color(0xFFEDE7F6), Color(0xFF7E57C2), StickerCategory.SEASONAL),
        StickerGlyph("s9", "🍰", "मधुरम्", Color(0xFFF3E5F5), Color(0xFF8E24AA), StickerCategory.ACTIVITY),
        StickerGlyph("s10", "🪔", "दीपः", Color(0xFFFFF8E1), Color(0xFFFF8F00), StickerCategory.DECO),
        StickerGlyph("s11", "🩵", "मेघहृदयम्", Color(0xFFE1F5FE), Color(0xFF039BE5), StickerCategory.LOVE),
        StickerGlyph("s12", "🦚", "मयूरः", Color(0xFFE0F2F1), Color(0xFF00796B), StickerCategory.ANIMALS)
    )

    val defaultPlacedStickers = listOf(
        PlacedSticker(
            id = "ps_initial",
            glyph = stickersCatalog.first { it.id == "s3" },
            offsetX = 160f,
            offsetY = -120f,
            scale = 1.25f
        )
    )

    val profileGridImages = listOf(
        R.drawable.img_sky_clouds to true,
        R.drawable.img_heritage_landmark to true,
        R.drawable.img_fluffy_puppy to false,
        R.drawable.img_aesthetic_lifestyle to false,
        R.drawable.img_avatar_main to false,
        R.drawable.img_sky_clouds to false
    )

    val giftItems = listOf(
        GiftItem("g1", "सुगन्धपुष्पगुच्छम्", "पुष्पं समर्पितं मित्रे प्रीतिर्वर्धते।", 120, "💐", BirthdaySoftPink),
        GiftItem("g2", "गीतासुभाषितग्रन्थः", "ज्ञानाग्निः सर्वकर्माणि भस्मसात्कुरुते।", 250, "📜", RecommendSoftGold),
        GiftItem("g3", "दीपावलि-मङ्गलदीपः", "तमसो मा ज्योतिर्गमय।", 180, "🪔", ChannelSoftAmber),
        GiftItem("g4", "शारदीय-मधुरभाजनम्", "मधुरं वचनं सौख्यं प्रददाति।", 95, "🍯", AvatarPeach)
    )

    val reactionEmojis = listOf("❤️", "👍", "✔️", "😄", "😮", "😢")
}
