package com.example.data

object SeedData {
    const val IMG_BIHU_REF = "drawable:img_bihu"
    const val IMG_PUJA_REF = "drawable:img_puja"

    val COURSE_TYPES = listOf("All", "Major", "Minor", "AEC", "SEC", "MDC", "VAC")
    val NOTICE_CATEGORIES = listOf("All", "Exam Form/Routine", "Scholarship", "University/General", "Holiday")
    val FESTIVAL_CATEGORIES = listOf("All", "Bihu Program", "Saraswati Puja", "College Week", "Debate & Quiz")

    val defaultSubjects: List<SubjectEntity> = listOf(
        "History",
        "Sociology",
        "Political Science",
        "Assamese",
        "English",
        "Education",
        "Economics",
        "Philosophy",
        "Geography"
    ).mapIndexed { idx, name -> SubjectEntity(name = name, sortOrder = idx) }

    val defaultBanners: List<BannerEntity> = listOf(
        BannerEntity(
            id = "b1",
            titleEn = "Rongali Bihu & Inter-College Fest 2027",
            titleAs = "ৰঙালী বিহু আৰু আন্তঃমহাবিদ্যালয় উৎসৱ",
            sub = "Live schedule, venue passes & cultural registrations across Assam colleges.",
            imgRef = IMG_BIHU_REF,
            cta = "Explore Festivals",
            gotoRoute = "festivals",
            publishAtEpochMs = 0L,
            createdAt = 1003L
        ),
        BannerEntity(
            id = "b2",
            titleEn = "Saraswati Puja & Academic Week Special",
            titleAs = "সৰস্বতী পূজা আৰু মহাবিদ্যালয় সপ্তাহ বিশেষ",
            sub = "Debate, quiz, wall magazine & cultural eve updates for BA students.",
            imgRef = IMG_PUJA_REF,
            cta = "View Events",
            gotoRoute = "festivals",
            publishAtEpochMs = 0L,
            createdAt = 1002L
        ),
        BannerEntity(
            id = "b3",
            titleEn = "BA Degree All Solved Q&A (1–12 Marks)",
            titleAs = "BA ডিগ্ৰীৰ গুৰুত্বপূৰ্ণ প্ৰশ্নোত্তৰ",
            sub = "Assamese medium solved answers with High Probability previous-year tags.",
            imgRef = "",
            cta = "Start Revision",
            gotoRoute = "qa",
            publishAtEpochMs = 0L,
            createdAt = 1001L
        )
    )

    val defaultNotes: List<NoteEntity> = listOf(
        NoteEntity(
            id = "n1",
            courseType = "Major",
            subject = "History",
            unit = "Unit 1",
            titleAs = "আহোম ৰাজত্বকালৰ প্ৰশাসনীয় ব্যৱস্থা (পাইক প্ৰথা)",
            titleEn = "Administrative System of the Ahom Kingdom (Paik System)",
            readTime = "8 min",
            updated = "22 Dec 2026",
            publishAtEpochMs = 0L,
            thumbnailRef = IMG_BIHU_REF,
            contentText = """
                ## আহোম ৰাজ্যৰ পাইক প্ৰথা (Paik System)

                আহোম ৰাজ্যৰ প্ৰশাসনীয় আৰু সামৰিক ব্যৱস্থাৰ মূল ভেটি আছিল **পাইক প্ৰথা**। স্বৰ্গদেউ প্ৰতাপ সিংহৰ দিনত মোমাই তামুলী বৰবৰুৱাই ইয়াক সুসংগঠিত ৰূপ দিছিল।

                • ১৫ বছৰৰ পৰা ৫০ বছৰৰ ভিতৰৰ প্ৰতিজন সুস্থ পুৰুষক 'পাইক' বোলা হৈছিল।
                • চাৰিজন (পাছলৈ তিনিজন) পাইকক লৈ একোটা 'গোট' গঠন কৰা হৈছিল।
                • প্ৰতিটো গোটৰ পৰা এজন পাইকে পাল পাতি ৰজাঘৰীয়া কাম বা যুদ্ধত অংশগ্ৰহণ কৰিছিল।
                • বিনিময়ত প্ৰতিজন পাইকে খেতিৰ বাবে ২ পুৰা মাটি (গা-মাটি) বিনাকৰে ভোগ কৰিবলৈ পাইছিল।

                ## ঐতিহাসিক গুৰুত্ব
                পাইক প্ৰথাৰ বাবেই আহোমসকলে ৬০০ বছৰ ধৰি সুদৃঢ় শাসন চলাইছিল আৰু মোগলৰ আক্ৰমণ প্ৰতিহত কৰিবলৈ সক্ষম হৈছিল।
            """.trimIndent(),
            createdAt = 2003L
        ),
        NoteEntity(
            id = "n2",
            courseType = "Minor",
            subject = "Sociology",
            unit = "Unit 2",
            titleAs = "সামাজিক পৰিৱৰ্তন: সংজ্ঞা, কাৰক আৰু অসমৰ প্ৰেক্ষাপট",
            titleEn = "Social Change: Definition, Factors & Assam Context",
            readTime = "6 min",
            updated = "20 Dec 2026",
            publishAtEpochMs = 0L,
            thumbnailRef = IMG_PUJA_REF,
            contentText = """
                ## সামাজিক পৰিৱৰ্তন (Social Change)

                মেকআইভাৰ আৰু পেজৰ মতে, “সামাজিক সম্পৰ্কৰ যিকোনো পৰিৱৰ্তনেই হৈছে সামাজিক পৰিৱৰ্তন।”

                • ভৌগোলিক কাৰক: নদী, বানপানী আৰু জলবায়ুৰ প্ৰভাৱত অসমৰ জনজীৱনৰ পৰিৱৰ্তন।
                • প্ৰযুক্তিবিদ্যা: আধুনিক যাতায়াত আৰু ডিজিটেল মাধ্যমে সমাজক দ্ৰুতভাৱে সলনি কৰিছে।
                • শিক্ষা ও সাংস্কৃতিক জাগৰণ: শংকৰদেৱৰ নৱবৈষ্ণৱ আন্দোলনৰ পৰা আধুনিক বিশ্ববিদ্যালয় শিক্ষালৈ অসমৰ সমাজব্যৱস্থা বিকশিত হৈছে।
            """.trimIndent(),
            createdAt = 2002L
        ),
        NoteEntity(
            id = "n3",
            courseType = "Major",
            subject = "Political Science",
            unit = "Unit 1",
            titleAs = "ভাৰতীয় সংবিধানৰ মৌলিক অধিকাৰসমূহ (অনুচ্ছেদ ১২–৩৫)",
            titleEn = "Fundamental Rights in the Indian Constitution",
            readTime = "7 min",
            updated = "18 Dec 2026",
            publishAtEpochMs = 0L,
            thumbnailRef = "",
            contentText = """
                ## মৌলিক অধিকাৰ (Fundamental Rights)

                ভাৰতীয় সংবিধানৰ তৃতীয় অংশত (অনুচ্ছেদ ১২–৩৫) নাগৰিকসকলক ছয়টা মৌলিক অধিকাৰ প্ৰদান কৰা হৈছে:

                ১. সমতাৰ অধিকাৰ (অনুচ্ছেদ ১৪–১৮)
                ২. স্বাধীনতাৰ অধিকাৰ (অনুচ্ছেদ ১৯–২২)
                ৩. শোষণৰ বিৰুদ্ধে অধিকাৰ (অনুচ্ছেদ ২৩–২৪)
                ৪. ধৰ্মীয় স্বাধীনতাৰ অধিকাৰ (অনুচ্ছেদ ২৫–২৮)
                ৫. সাংস্কৃতিক আৰু শৈক্ষিক অধিকাৰ (অনুচ্ছেদ ২৯–৩০)
                ৬. সাংবিধানিক প্ৰতিকাৰৰ অধিকাৰ (অনুচ্ছেদ ৩২)
            """.trimIndent(),
            createdAt = 2001L
        )
    )

    val defaultQas: List<QaEntity> = listOf(
        QaEntity(
            id = "q1",
            subject = "History",
            unit = "Unit 1",
            marks = 2,
            repeated = true,
            qAs = "পাইক প্ৰথাৰ প্ৰথম সুসংগঠক কোন আছিল?",
            qEn = "Who reorganized the Paik system?",
            aAs = "স্বৰ্গদেউ প্ৰতাপ সিংহৰ ৰাজত্বকালত মোমাই তামুলী বৰবৰুৱাই পাইক প্ৰথাক সুসংগঠিত ৰূপ দিছিল।",
            createdAt = 3003L
        ),
        QaEntity(
            id = "q2",
            subject = "History",
            unit = "Unit 1",
            marks = 5,
            repeated = true,
            qAs = "শৰাইঘাটৰ যুদ্ধৰ (১৬৭১) ঐতিহাসিক গুৰুত্ব আলোচনা কৰা।",
            qEn = "Significance of Battle of Saraighat (1671).",
            aAs = "লাচিত বৰফুকনৰ নেতৃত্বত আহোম সেনাই মোগল সেনাপতি ৰাম সিংহক পৰাস্ত কৰি অসমৰ স্বাধীনতা ৰক্ষা কৰিছিল।",
            createdAt = 3002L
        ),
        QaEntity(
            id = "q3",
            subject = "Sociology",
            unit = "Unit 2",
            marks = 10,
            repeated = true,
            qAs = "সংস্কৃতি আৰু সভ্যতাৰ মাজৰ মূল পাৰ্থক্যসমূহ লিখা।",
            qEn = "Differences between Culture and Civilization.",
            aAs = "সংস্কৃতি হৈছে আমাৰ আচাৰ-ব্যৱহাৰ, কলা ও মূল্যবোধ (অভ্যন্তৰীণ)। সভ্যতা হৈছে ভৌতিক উন্নতি ও প্ৰযুক্তিবিদ্যা (বাহ্যিক)।",
            createdAt = 3001L
        )
    )

    val defaultSyllabus: List<SyllabusUnitEntity> = listOf(
        SyllabusUnitEntity(
            id = "s-h1",
            subject = "History",
            paperName = "History of Assam (1228–1826)",
            credits = 4,
            unit = "Unit 1",
            title = "Early Ahom State Formation & Sukapha",
            topics = "Sources, Buranjis, Paik & Khel framework",
            sortOrder = 0
        ),
        SyllabusUnitEntity(
            id = "s-h2",
            subject = "History",
            paperName = "History of Assam (1228–1826)",
            credits = 4,
            unit = "Unit 2",
            title = "Ahom-Mughal Relations & Conflicts",
            topics = "Saraighat (1671), Itakhuli (1682)",
            sortOrder = 1
        ),
        SyllabusUnitEntity(
            id = "s-h3",
            subject = "History",
            paperName = "History of Assam (1228–1826)",
            credits = 4,
            unit = "Unit 3",
            title = "Society, Economy & Religion",
            topics = "Agriculture, Neo-Vaishnavite movement",
            sortOrder = 2
        ),
        SyllabusUnitEntity(
            id = "s-s1",
            subject = "Sociology",
            paperName = "Social Change & Development",
            credits = 4,
            unit = "Unit 1",
            title = "Concept & Theories of Social Change",
            topics = "Evolutionary, Cyclical, Conflict views",
            sortOrder = 0
        ),
        SyllabusUnitEntity(
            id = "s-s2",
            subject = "Sociology",
            paperName = "Social Change & Development",
            credits = 4,
            unit = "Unit 2",
            title = "Factors of Change in Assam",
            topics = "Technology, Geography, Education",
            sortOrder = 1
        )
    )

    val defaultNotices: List<NoticeEntity> = listOf(
        NoticeEntity(
            id = "nt1",
            pinned = true,
            category = "Exam Form/Routine",
            date = "22 Dec 2026",
            uni = "Gauhati University",
            title = "BA Exam Form Fill-Up Extended till 05 Jan 2027",
            desc = "Submit online exam forms via the university portal with standard fees.",
            publishAtEpochMs = 0L,
            createdAt = 4003L
        ),
        NoticeEntity(
            id = "nt2",
            pinned = true,
            category = "Scholarship",
            date = "20 Dec 2026",
            uni = "All Assam Universities",
            title = "Ishan Uday & Pragyan Bharati Renewal Open",
            desc = "Upload income certificate and marksheet on NSP portal.",
            publishAtEpochMs = 0L,
            createdAt = 4002L
        ),
        NoticeEntity(
            id = "nt3",
            pinned = false,
            category = "Holiday",
            date = "15 Dec 2026",
            uni = "Cotton University",
            title = "Winter Break & Magh Bihu Holiday Schedule 2027",
            desc = "Closed from 13 Jan to 17 Jan 2027.",
            publishAtEpochMs = 0L,
            createdAt = 4001L
        )
    )

    val defaultFestivals: List<FestivalEntity> = listOf(
        FestivalEntity(
            id = "f1",
            category = "Bihu Program",
            title = "Rongali Bihu & Cultural Evening 2027",
            college = "Goalpara College, Assam",
            date = "18 Jan 2027",
            time = "04:30 PM",
            venue = "Open-Air Auditorium",
            imgRef = IMG_BIHU_REF,
            desc = "Mukoli Bihu, Dhol-Pepa performance, and traditional attire showcase.",
            publishAtEpochMs = 0L,
            createdAt = 5002L
        ),
        FestivalEntity(
            id = "f2",
            category = "Saraswati Puja",
            title = "Saraswati Puja & Literary Meet",
            college = "Cotton University, Guwahati",
            date = "02 Feb 2027",
            time = "08:00 AM",
            venue = "Main Campus Courtyard",
            imgRef = IMG_PUJA_REF,
            desc = "Pushpanjali, book exhibition, and wall magazine inauguration.",
            publishAtEpochMs = 0L,
            createdAt = 5001L
        )
    )

    val defaultQaPdfs: List<QaPdfEntity> = listOf(
        QaPdfEntity(
            id = "pdf1",
            subject = "History",
            title = "BA History — Paik System & Ahom Kingdom Solved Q&A (2, 5, 10 Marks)",
            sizeLabel = "1.2 MB",
            date = "22 Dec 2026",
            localUri = "",
            url = "https://qurick.in/pdfs/history-ahom-qa.pdf",
            publishAtEpochMs = 0L,
            createdAt = 6003L
        ),
        QaPdfEntity(
            id = "pdf2",
            subject = "Sociology",
            title = "BA Sociology — Social Change & Assam Context Exam PDF",
            sizeLabel = "950 KB",
            date = "20 Dec 2026",
            localUri = "",
            url = "https://qurick.in/pdfs/sociology-social-change-qa.pdf",
            publishAtEpochMs = 0L,
            createdAt = 6002L
        ),
        QaPdfEntity(
            id = "pdf3",
            subject = "Political Science",
            title = "Indian Constitution Fundamental Rights — Repeated Questions PDF",
            sizeLabel = "1.4 MB",
            date = "18 Dec 2026",
            localUri = "",
            url = "https://qurick.in/pdfs/polsc-rights-qa.pdf",
            publishAtEpochMs = 0L,
            createdAt = 6001L
        )
    )

    val faqs: List<FaqItem> = listOf(
        FaqItem(
            id = "faq1",
            question = "Qurick-ত অসমীয়া মাধ্যমৰ সকলো BA নোটছ বিনামূলীয়াকৈ পঢ়িব পাৰিনে?",
            answer = "হয়! Qurick-ত Gauhati University, Dibrugarh University, Cotton University আদিৰ BA Major, Minor, AEC, SEC, MDC আৰু VAC বিষয়ৰ নোটছ আৰু প্ৰশ্নোত্তৰ উপলব্ধ।"
        ),
        FaqItem(
            id = "faq2",
            question = "How do I download Question & Answer PDFs for offline study?",
            answer = "Open \"PDF for Q&A\" from the Home screen, filter by your subject, and tap \"Download PDF\". You can also bookmark study notes to access them in the Saved / Offline section."
        ),
        FaqItem(
            id = "faq3",
            question = "Can I switch the app to Dark Mode or change the language?",
            answer = "Yes! Open the sidebar menu (☰), tap \"App Settings\", and switch between Light/Dark Mode, Assamese/English language, and Reader Font Size."
        ),
        FaqItem(
            id = "faq4",
            question = "Why are screenshots and copy blocked inside Qurick?",
            answer = "To protect copyrighted study notes and exam materials prepared for students, text copying and background screen capture shields are built into Qurick. You can also toggle strict Android screenshot protection in App Settings."
        ),
        FaqItem(
            id = "faq5",
            question = "Where can I check exam form dates and university notices?",
            answer = "Tap \"Notices\" on the Home page or open \"Notices & Alerts\" from the sidebar menu for pinned exam form deadlines, routines, scholarships, and holiday notices."
        )
    )

    val january2027Highlights: Map<Int, String> = mapOf(
        5 to "Exam Form Last Date",
        13 to "Magh Bihu Holiday",
        14 to "Magh Bihu Holiday",
        15 to "Magh Bihu Holiday",
        16 to "Magh Bihu Holiday",
        17 to "Magh Bihu Holiday",
        18 to "Rongali Bihu Cultural Program",
        22 to "BA Notice Update"
    )
}
