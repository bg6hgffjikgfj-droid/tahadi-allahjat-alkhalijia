package com.example.data.phrases

import com.example.model.GulfCountry
import com.example.model.GulfPhrase
import com.example.model.PhraseDifficulty

val omanAndBahrainPhrases: List<GulfPhrase> = listOf(
    // --- سلطنة عُمان (20 عبارة) ---
    GulfPhrase(
        id = 81,
        phrase = "مو علوم؟",
        country = GulfCountry.OMAN,
        sharedCountries = emptyList(),
        correctMeaning = "ما الأخبار وما الجديد لديك؟",
        wrongMeanings = listOf(
            "ما المادة الدراسية المفضلة لديك؟",
            "أين تقع المدرسة الجديدة؟",
            "كم الساعة الآن تقريباً؟"
        ),
        exampleSentence = "حياك الله يا سالم، مو علوم مو أخبار؟",
        funExplanation = "التحية العُمانية الأصيلة الأشهر، والرد التقليدي عليها يكون: (ما شي علوم، علوم الخير).",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 82,
        phrase = "هين",
        country = GulfCountry.OMAN,
        sharedCountries = emptyList(),
        correctMeaning = "أين؟ للسؤال عن المكان",
        wrongMeanings = listOf(
            "سهل وبسيط جداً",
            "متى ستبدأ الرحلة؟",
            "كيف حال الجو هناك؟"
        ),
        exampleSentence = "هين رحت أمس؟ دورناك في المجلس وما حصلناك!",
        funExplanation = "في بعض اللهجات العُمانية تُنطق (أين) كـ (هين)، وتختلف عن كلمة (هيّن) بمعنى سهل.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 83,
        phrase = "غاشي",
        country = GulfCountry.OMAN,
        sharedCountries = emptyList(),
        correctMeaning = "يضحك بشدة هستيرية لا تتوقف",
        wrongMeanings = listOf(
            "غاضب جداً ويكاد ينفجر",
            "شبعان بعد وليمة كبيرة",
            "غائب عن العمل اليوم"
        ),
        exampleSentence = "من النكتة اللي قالها صار الولد غاشي من الضحك!",
        funExplanation = "تعبير عُماني طريف للغاية يصف الضحك الذي يكاد يُغشى على صاحبه من شدته!",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 84,
        phrase = "سمت",
        country = GulfCountry.OMAN,
        sharedCountries = emptyList(),
        correctMeaning = "اسكت أو توقف عن الكلام فوراً",
        wrongMeanings = listOf(
            "اتجه نحو الشمال",
            "افتح النافذة قليلاً",
            "ارفع صوتك ليسمعك الجميع"
        ),
        exampleSentence = "سمت يا ولد خلنا نسمع نشرة الأخبار!",
        funExplanation = "تُقال باللهجة العُمانية المحلية لطلب الهدوء والصمت.",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 85,
        phrase = "حروز",
        country = GulfCountry.OMAN,
        sharedCountries = emptyList(),
        correctMeaning = "أسرار مخفية أو تعاويذ وأوراق محفوظة بعناية",
        wrongMeanings = listOf(
            "مفاتيح السيارة الجديدة",
            "أكواب القهوة الفخارية",
            "حبات اللوز المحمصة"
        ),
        exampleSentence = "ما طاع يخبرنا الخلطة السرية، كأنها حروز!",
        funExplanation = "كلمة تراثية عُمانية عميقة تُطلق مجازاً على الأسرار التي لا يبوح بها صاحبها.",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),
    GulfPhrase(
        id = 86,
        phrase = "برايه",
        country = GulfCountry.OMAN,
        sharedCountries = listOf(GulfCountry.UAE),
        correctMeaning = "لا بأس، دعه وشأنه ولا تهتم للأمر",
        wrongMeanings = listOf(
            "برأيه الشخصي هذا خطأ",
            "أمر مهم يجب حله فوراً",
            "ممتاز ونال إعجاب الجميع"
        ),
        exampleSentence = "تأخر علينا خمس دقايق؟ برايه مسامحينه اليوم.",
        funExplanation = "كلمة مريحة للأعصاب في عُمان والإمارات معناها (مش مشكلة / خله يمر).",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 87,
        phrase = "دغص",
        country = GulfCountry.OMAN,
        sharedCountries = emptyList(),
        correctMeaning = "ممتلئ ومكتظ جداً بالمكان أو بالطعام",
        wrongMeanings = listOf(
            "فارغ تماماً ولا يوجد به أحد",
            "بارد ومنعش كالماء",
            "ضائع في وسط المدينة"
        ),
        exampleSentence = "اليوم الشارع دغص بالسيارات بسبب المهرجان!",
        funExplanation = "وصف عُماني قوي للازدحام الشديد أو الامتلاء حتى آخر حد.",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),
    GulfPhrase(
        id = 88,
        phrase = "واجد",
        country = GulfCountry.OMAN,
        sharedCountries = listOf(GulfCountry.UAE, GulfCountry.BAHRAIN, GulfCountry.SAUDI),
        correctMeaning = "كثير جداً",
        wrongMeanings = listOf(
            "عثر على شيء مفقود",
            "قليل جداً لا يكفي",
            "وحيد في الغرفة"
        ),
        exampleSentence = "شكراً واجد على الاستقبال الطيب والقهوة الزينة!",
        funExplanation = "تُستخدم بكثرة في عُمان (وتقابلها وايد في الإمارات والكويت والبحرين) بمعنى كثير.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 89,
        phrase = "سح",
        country = GulfCountry.OMAN,
        sharedCountries = emptyList(),
        correctMeaning = "التمر اليابس أو الرطب المحفوظ",
        wrongMeanings = listOf(
            "سحب المطر الكثيفة",
            "ساحة اللعب الرملية",
            "الصوت العالي في السوق"
        ),
        exampleSentence = "قدموا للضيوف القهوة العُمانية مع السح والرهش.",
        funExplanation = "في السلطنة يُسمى التمر بـ (السح)، وهو رفيق القهوة العُمانية الدائم.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 90,
        phrase = "ما رمت",
        country = GulfCountry.OMAN,
        sharedCountries = listOf(GulfCountry.UAE),
        correctMeaning = "لم أستطع أو لم أتمكن من فعل ذلك",
        wrongMeanings = listOf(
            "لم أرمِ الكرة نحو المرمى",
            "لم أنم طوال الليل",
            "لم أفهم السؤال جيداً"
        ),
        exampleSentence = "حاولت أرفع الصندوق الثقيل بس ما رمت والله!",
        funExplanation = "مشتقة من (رامَ يروم) أي استطاع أو قدر، وهي من فصيح اللهجة العُمانية والإماراتية.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 91,
        phrase = "جونية",
        country = GulfCountry.OMAN,
        sharedCountries = listOf(GulfCountry.UAE, GulfCountry.BAHRAIN, GulfCountry.QATAR, GulfCountry.KUWAIT),
        correctMeaning = "كيس كبير من الخيش لحفظ الأرز أو الحبوب",
        wrongMeanings = listOf(
            "عملة معدنية قديمة",
            "طاولة خشبية دائرية",
            "نبتة عطرية تنمو في الجبال"
        ),
        exampleSentence = "اشترينا جونية عيش تكفي العائلة شهر كامل.",
        funExplanation = "كلمة تراثية معروفة في عُمان والخليج لأكياس الأرز والقمح الكبيرة.",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 92,
        phrase = "قحفية",
        country = GulfCountry.OMAN,
        sharedCountries = listOf(GulfCountry.UAE, GulfCountry.BAHRAIN, GulfCountry.QATAR, GulfCountry.KUWAIT),
        correctMeaning = "الطاقية أو القبعة القماشية التي تُلبس تحت الغترة",
        wrongMeanings = listOf(
            "القهوة المرة بدون سكر",
            "حذاء جلدي للرحلات",
            "أداة لصنع الخبز"
        ),
        exampleSentence = "الكمّة العُمانية تشبه القحفية لكنها مطرزة بألوان جميلة.",
        funExplanation = "غطاء الرأس القطني التقليدي، وتتميز عُمان بالكمّة المطرزة الشهيرة.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 93,
        phrase = "كرفاية",
        country = GulfCountry.OMAN,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.UAE),
        correctMeaning = "السرير الخشبي للنوم",
        wrongMeanings = listOf(
            "نافذة البيت العلوية",
            "مرآة صغيرة للجيب",
            "مروحة السقف الكهربائية"
        ),
        exampleSentence = "بعد التعب والدوام ما في أحلى من الكرفاية!",
        funExplanation = "من الكلمات الخليجية التراثية الطريفة في عُمان والبحرين والإمارات بمعنى السرير.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 94,
        phrase = "تتون",
        country = GulfCountry.OMAN,
        sharedCountries = emptyList(),
        correctMeaning = "صغير جداً في الحجم أو العمر",
        wrongMeanings = listOf(
            "ضخم وطويل القامة",
            "جديد وغالي الثمن",
            "ملون بألوان زاهية"
        ),
        exampleSentence = "شوف هذا الهر الصغير، حلاته تتون!",
        funExplanation = "كلمة عُمانية لطيفة ومحلية جداً لوصف الأشياء الصغيرة أو الأطفال الصغار.",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),
    GulfPhrase(
        id = 95,
        phrase = "عجب",
        country = GulfCountry.OMAN,
        sharedCountries = emptyList(),
        correctMeaning = "إذن، أو في هذه الحالة",
        wrongMeanings = listOf(
            "مدهش وغريب للغاية",
            "نوع من الحلويات",
            "لا أريد ذلك مطلقاً"
        ),
        exampleSentence = "خلص الشحن؟ عجب جيب الشاحن من الغرفة بسرعة!",
        funExplanation = "تُستخدم في عُمان بنفس معنى (عيل) في قطر والبحرين والكويت — فخ ممتع للمتحدين!",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 96,
        phrase = "ينتجل",
        country = GulfCountry.OMAN,
        sharedCountries = emptyList(),
        correctMeaning = "يتقلب أو يسقط فجأة أو يتدحرج",
        wrongMeanings = listOf(
            "ينجح في الامتحان بتفوق",
            "ينتظر دوره في الصف",
            "ينتقل إلى مدينة أخرى"
        ),
        exampleSentence = "تعثر بالحصاة وكاد ينتجل من فوق الدرج!",
        funExplanation = "كلمة عُمانية محلية صعبة جداً على غير أهل السلطنة وتعني الانقلاب أو السقوط.",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),
    GulfPhrase(
        id = 97,
        phrase = "مو ذي الحالة",
        country = GulfCountry.OMAN,
        sharedCountries = emptyList(),
        correctMeaning = "ما هذا الوضع الغريب أو هذه الفوضى!",
        wrongMeanings = listOf(
            "أهلاً وسهلاً بك في بيتنا",
            "ما أروع هذا المنظر الطبيعي",
            "متى نبدأ في تناول العشاء؟"
        ),
        exampleSentence = "كل الغرفة أوراق وألعاب، مو ذي الحالة يا جماعة!",
        funExplanation = "عبارة استنكار مضحكة تُقال عند دخول غرفة غير مرتبة أو رؤية موقف فوضوي.",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 98,
        phrase = "خلاف",
        country = GulfCountry.OMAN,
        sharedCountries = emptyList(),
        correctMeaning = "لاحقاً أو بعد قليل",
        wrongMeanings = listOf(
            "شجار وخصام بين شخصين",
            "عكس الاتجاه الصحيح",
            "مشكلة عائلية قديمة"
        ),
        exampleSentence = "ما عليك أمر، بنتصل فيك خلاف ونحدد الموعد.",
        funExplanation = "في الفصحى تعني خصاماً، لكن في اللهجة العُمانية تعني (بعدين / لاحقاً)!",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 99,
        phrase = "زاهب",
        country = GulfCountry.OMAN,
        sharedCountries = listOf(GulfCountry.UAE, GulfCountry.QATAR),
        correctMeaning = "جاهز ومستعد تماماً",
        wrongMeanings = listOf(
            "ذاهب في رحلة بعيدة",
            "متأخر عن الحضور",
            "نائم ولم يستيقظ بعد"
        ),
        exampleSentence = "الشاي والقهوة زاهبين، تفضلوا حياكم في المجلس!",
        funExplanation = "كلمة ترحيب واستعداد مشهورة في عُمان والإمارات وقطر.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 100,
        phrase = "شوب",
        country = GulfCountry.OMAN,
        sharedCountries = listOf(GulfCountry.UAE),
        correctMeaning = "حرارة الجو المرتفعة والرطوبة الخانقة",
        wrongMeanings = listOf(
            "المحل التجاري الكبير",
            "نسيم البحر البارد",
            "موجة مطر غزيرة"
        ),
        exampleSentence = "اليوم الجو شوب بره، احسن نجلس داخل عند المكيف.",
        funExplanation = "رغم شبهها بـ (Shop) بالإنجليزية، معناها في عُمان والإمارات الحر والرطوبة!",
        difficulty = PhraseDifficulty.EXPERT
    ),

    // --- مملكة البحرين (20 عبارة) ---
    GulfPhrase(
        id = 101,
        phrase = "شحوال",
        country = GulfCountry.BAHRAIN,
        sharedCountries = emptyList(),
        correctMeaning = "كيف الحال والأحوال؟",
        wrongMeanings = listOf(
            "ما اسم هذا الشارع؟",
            "كم سعر هذه السمكة؟",
            "هل انتهى العمل اليوم؟"
        ),
        exampleSentence = "هلا والله بوجاسم، شحوال وشحوال العيال؟",
        funExplanation = "التحية البحرينية المحببة الأشهر التي تميز لهجة أهل البحرين فوراً.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 102,
        phrase = "متسبب",
        country = GulfCountry.BAHRAIN,
        sharedCountries = emptyList(),
        correctMeaning = "شخص يفتعل المشاكل أو يمازح الناس باستفزاز طريف",
        wrongMeanings = listOf(
            "صاحب مشاريع وأعمال تجارية",
            "هادئ ويتجنب الحديث مع الآخرين",
            "متعاون يساعد الجميع بصمت"
        ),
        exampleSentence = "ياخي أنت وايد متسبب، كل شوي تقط نكتة على أخوك!",
        funExplanation = "وصف بحريني كوميدي للشخص الذي (يدور الحرشة) والمقالب بين أصحابه.",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 103,
        phrase = "أفا عليك",
        country = GulfCountry.BAHRAIN,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.QATAR, GulfCountry.UAE, GulfCountry.SAUDI, GulfCountry.OMAN),
        correctMeaning = "لا تقلق أبداً، طلبك مجاب وبكل سرور",
        wrongMeanings = listOf(
            "غضبت منك ولن أساعدك",
            "للأسف انتهى الوقت الآن",
            "اعتذر منك لعدم تمكني"
        ),
        exampleSentence = "تقدر توصلني المطار بكرة؟ أفا عليك، بساعة أكون عندك!",
        funExplanation = "عبارة نخوة خليجية تجمع كل الدول الست وتدل على الشهامة والاستعداد الفوري.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 104,
        phrase = "چم",
        country = GulfCountry.BAHRAIN,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.QATAR),
        correctMeaning = "كم؟ للسؤال عن العدد أو السعر",
        wrongMeanings = listOf(
            "صالة الرياضة واللياقة",
            "نعم وبالتأكيد",
            "أين تركت سيارتك؟"
        ),
        exampleSentence = "لو سمحت، بـ چم هذا العطر؟",
        funExplanation = "تُقلب الكاف إلى حرف (چ) في البحرين والكويت وقطر عند السؤال عن السعر أو العدد.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 105,
        phrase = "مفلت",
        country = GulfCountry.BAHRAIN,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.QATAR),
        correctMeaning = "مرمي بإهمال في كل مكان ودون ترتيب",
        wrongMeanings = listOf(
            "مرتب ومنسق في خزانته",
            "مغلف بورق الهدايا الفاخر",
            "مقفول بمفتاح حديدي"
        ),
        exampleSentence = "ليش أغراضك مفلتة في الصالة جذي؟!",
        funExplanation = "جملة الأمهات الأشهر في البحرين والخليج عند رؤية الأحذية والألعاب مبعثرة!",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 106,
        phrase = "بند",
        country = GulfCountry.BAHRAIN,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.QATAR, GulfCountry.UAE),
        correctMeaning = "أغلق الباب أو أطفئ الضوء والجهاز",
        wrongMeanings = listOf(
            "افتح النوافذ للتهوية",
            "اربط الحبل بإحكام",
            "شغّل التلفاز على الأخبار"
        ),
        exampleSentence = "بند الليت وبند الباب وراك وإنت طالع!",
        funExplanation = "كلمة أساسية في البيت البحريني والخليجي، و(الليت) معناها المصباح الكهربائي!",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 107,
        phrase = "لا تتحجج",
        country = GulfCountry.BAHRAIN,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.QATAR),
        correctMeaning = "لا تختلق الأعذار الواهية",
        wrongMeanings = listOf(
            "لا تسافر في موسم الصيف",
            "لا تتحدث بصوت منخفض",
            "لا تنسَ أخذ مفاتيحك"
        ),
        exampleSentence = "لا تتحجج بالزحمة، الطريق اليوم فاضي تماماً!",
        funExplanation = "مأخوذة من الحجة والعذر، وتُقال لمن يبحث عن أي سبب للتهرب من الحضور.",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 108,
        phrase = "حزاوي",
        country = GulfCountry.BAHRAIN,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.QATAR),
        correctMeaning = "القصص والحكايات الشعبية القديمة",
        wrongMeanings = listOf(
            "الأحذية التقليدية الجلدية",
            "مناطق الغوص العميقة",
            "نباتات صحراوية طبية"
        ),
        exampleSentence = "كنا نجتمع حول يدتي بالليل نسمع منها حزاوي الأوليين.",
        funExplanation = "جمع (حزاية) وهي الحكاية الشعبية التراثية في البحرين والكويت وقطر.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 109,
        phrase = "متخرخش",
        country = GulfCountry.BAHRAIN,
        sharedCountries = emptyList(),
        correctMeaning = "مهتز وغير متزن أو يصدر صوت اهتزاز",
        wrongMeanings = listOf(
            "ثابت وقوي كالجبل",
            "سعيد ومبتسم للجميع",
            "نظيف ومرتب كالجديد"
        ),
        exampleSentence = "الكرسي هذا متخرخش، انتبه لا يطيح فيك!",
        funExplanation = "وصف صوتي وبصري طريف لأي شيء مفكك ويهتز أو لشخص متوتر القوى.",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),
    GulfPhrase(
        id = 110,
        phrase = "عفسة",
        country = GulfCountry.BAHRAIN,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.QATAR),
        correctMeaning = "فوضى عارمة أو لخبطة وازدحام شديد",
        wrongMeanings = listOf(
            "عصير فواكه بارد ومنعش",
            "عزيمة كبيرة في قاعة فاخرة",
            "هدوء تام في المكتبة"
        ),
        exampleSentence = "بعد المطبخ والطبخ صارت الدنيا عفسة!",
        funExplanation = "كلمة بحرينية وخليجية يومية تعبّر عن الفوضى سواء في الغرفة أو في جدول المواعيد!",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 111,
        phrase = "يستعبط",
        country = GulfCountry.BAHRAIN,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.QATAR, GulfCountry.SAUDI),
        correctMeaning = "يتظاهر بعدم الفهم لإضحاك الآخرين أو التهرب",
        wrongMeanings = listOf(
            "يبذل جهداً كبيراً في الدراسة",
            "يحترم المواعيد بدقة متناهية",
            "يعمل في التجارة البحرية"
        ),
        exampleSentence = "تراه فاهم السالفة كلها بس قاعد يستعبط علينا!",
        funExplanation = "تُقال للصديق الذي يرتدي قناع البراءة والجهل ليخرج من مأزق أو يضحك الجلسة.",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 112,
        phrase = "چاكليت",
        country = GulfCountry.BAHRAIN,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.QATAR),
        correctMeaning = "الشوكولاتة والحلوى المغلفة",
        wrongMeanings = listOf(
            "السترة الشتوية الثقيلة",
            "مفتاح الباب الرئيسي",
            "شاي بالزنجبيل والحليب"
        ),
        exampleSentence = "خذ لك قطعة چاكليت مع القهوة العربية.",
        funExplanation = "نطق محلي لطيف لكلمة (Chocolate) بالقلب الخليجي الشهير (چ).",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 113,
        phrase = "خنيفسان",
        country = GulfCountry.BAHRAIN,
        sharedCountries = emptyList(),
        correctMeaning = "الخنفساء الصغيرة، أو لقب طريف لشخص صغير وسريع",
        wrongMeanings = listOf(
            "طائر النسر الجارح",
            "نوع من الحلويات البحرينية",
            "السفينة الكبيرة ذات الأشرعة"
        ),
        exampleSentence = "يدتي كانت تناديني خنيفسان يوم كنت صغير وأركض بالبيت.",
        funExplanation = "تصغير طريف للخنفساء في اللهجة البحرينية، ويُستخدم أحياناً للمداعبة.",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),
    GulfPhrase(
        id = 114,
        phrase = "طاح حظه",
        country = GulfCountry.BAHRAIN,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.QATAR),
        correctMeaning = "وقع في موقف محرج ومضحك أو خاب مسعاه",
        wrongMeanings = listOf(
            "ربح الجائزة الكبرى في المسابقة",
            "سقط هاتفه من الطابق العلوي",
            "سافر في رحلة سياحية فاخرة"
        ),
        exampleSentence = "جاء بيسوي حركة بطل قدام الشباب وزلق، طاح حظه!",
        funExplanation = "تعبير ساخر خفيف يُقال عند تحول الاستعراض الواثق إلى موقف كوميدي محرج!",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 115,
        phrase = "بستوك",
        country = GulfCountry.BAHRAIN,
        sharedCountries = listOf(GulfCountry.KUWAIT),
        correctMeaning = "برطمان أو وعاء لحفظ المخللات والأطعمة",
        wrongMeanings = listOf(
            "قبعة بحرية تقليدية",
            "ساحة سباق الخيل",
            "رسالة ورقية مختومة"
        ),
        exampleSentence = "حط المخلل في البستوك وسكره زين عشان ما يخترب.",
        funExplanation = "كلمة تراثية بحرينية وكويتية لأواني التخزين الفخارية أو الزجاجية القديمة.",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),
    GulfPhrase(
        id = 116,
        phrase = "مقحوص",
        country = GulfCountry.BAHRAIN,
        sharedCountries = emptyList(),
        correctMeaning = "ناقص أو مقصوص من طرفه أو مختصر",
        wrongMeanings = listOf(
            "طويل وممتد بلا نهاية",
            "مملوء حتى الحافة",
            "ملون بخطوط ذهبية"
        ),
        exampleSentence = "الكيكة شكلها مقحوص من الزاوية، من أكل منها قبل الضيوف؟",
        funExplanation = "كلمة بحرينية دقيقة جداً تصف الشيء الذي انتُقص أو قُضم جزء من طرفه!",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),
    GulfPhrase(
        id = 117,
        phrase = "شلاخ",
        country = GulfCountry.BAHRAIN,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.QATAR),
        correctMeaning = "كثير المبالغة والتأليف في القصص",
        wrongMeanings = listOf(
            "صادق ولا يغير حرفاً",
            "نحات يصنع التحف الخشبية",
            "مزارع يزرع النخيل"
        ),
        exampleSentence = "يقول صاد سمكة قد السيارة! والله إنك أكبر شلاخ!",
        funExplanation = "تُقال بضحك للصديق الذي يضيف بهارات خيالية على كل قصة يحكيها.",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 118,
        phrase = "دروازة",
        country = GulfCountry.BAHRAIN,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.QATAR),
        correctMeaning = "البوابة الكبيرة للحي أو البيت التراثي",
        wrongMeanings = listOf(
            "المطبخ الخارجي الصغير",
            "بركة السباحة في الحوش",
            "مخزن التمور والبهارات"
        ),
        exampleSentence = "التقينا عند الدروازة القديمة في المحرق.",
        funExplanation = "كلمة تاريخية معروفة لبوابات الأسوار والأحياء القديمة في البحرين والكويت وقطر.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 119,
        phrase = "مخشوش",
        country = GulfCountry.BAHRAIN,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.QATAR),
        correctMeaning = "مخبأ ومستور بعيداً عن الأنظار",
        wrongMeanings = listOf(
            "معروض في واجهة المتجر",
            "مكسور إلى نصفين",
            "مغسول ومجفف بالشمس"
        ),
        exampleSentence = "أكيد مخشوش عنده كيس الحلوى في الدرج الأخير!",
        funExplanation = "مشتقة من (خشّ) أي خبّأ، وتُقال لكل شيء سري ومخفي عن أعين الآخرين.",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 120,
        phrase = "تتنغص",
        country = GulfCountry.BAHRAIN,
        sharedCountries = listOf(GulfCountry.KUWAIT),
        correctMeaning = "تُرسل طبقاً صغيراً من الطعام اللذيذ للأهل والجيران",
        wrongMeanings = listOf(
            "تنقص من سعر البضاعة",
            "تغضب من تأخر الزيارة",
            "تبحث عن وصفة في كتاب"
        ),
        exampleSentence = "سوت الوالدة هريس وتنغصت منه لكل الجيران.",
        funExplanation = "من أجمل العادات البحرينية والكويتية؛ الـ (نغصة) هي إهداء حصة خاصة من الأكل للأحبة.",
        difficulty = PhraseDifficulty.EXPERT
    )
)
