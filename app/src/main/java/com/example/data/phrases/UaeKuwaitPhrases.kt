package com.example.data.phrases

import com.example.model.GulfCountry
import com.example.model.GulfPhrase
import com.example.model.PhraseDifficulty

val uaeAndKuwaitPhrases: List<GulfPhrase> = listOf(
    // --- الإمارات العربية المتحدة (20 عبارة) ---
    GulfPhrase(
        id = 41,
        phrase = "رمسة",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.OMAN),
        correctMeaning = "الكلام والحديث والسوالف بين الناس",
        wrongMeanings = listOf(
            "غمزة بالعين للمزاح",
            "أكلة شعبية بالتمر والزبدة",
            "سفينة خشبية تقليدية"
        ),
        exampleSentence = "رمستكم حلوة يا الربع وما ينمل منها!",
        funExplanation = "أشهر كلمة إماراتية وعُمانية بمعنى الحديث والكلام، ويُقال (يرمس) أي يتكلم.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 42,
        phrase = "غوازي",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.OMAN, GulfCountry.BAHRAIN),
        correctMeaning = "النقود والفلوس والأموال",
        wrongMeanings = listOf(
            "النجوم الساطعة في السماء",
            "المفاتيح القديمة للأبواب",
            "أصوات الطيور عند الفجر"
        ),
        exampleSentence = "عندك غوازي كاش ولا بتدفع بالبطاقة؟",
        funExplanation = "تعود تاريخياً إلى عملة قديمة كانت متداولة في المنطقة وصارت تعني المال عموماً.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 43,
        phrase = "خاشوقة",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.QATAR, GulfCountry.KUWAIT),
        correctMeaning = "ملعقة الطعام",
        wrongMeanings = listOf(
            "وسادة النوم القطنية",
            "المظلة الشمسية",
            "حذاء رياضي خفيف"
        ),
        exampleSentence = "عطني خاشوقة زيادة حق المجبوس لو سمحت.",
        funExplanation = "كلمة أصيلة مشتركة في الإمارات والبحرين وقطر والكويت لكل أنواع الملاعق.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 44,
        phrase = "يا ريال",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.QATAR, GulfCountry.OMAN),
        correctMeaning = "يا رجل، تُقال للتعجب أو التهدئة",
        wrongMeanings = listOf(
            "يا له من سعر رخيص جداً",
            "وقت العودة إلى المنزل",
            "اسم طائر صحراوي نادر"
        ),
        exampleSentence = "يا ريال هونها وتهون، الموضوع أبسط مما تتخيل!",
        funExplanation = "في الإمارات وقطر وعُمان تُقلب الجيم ياءً في كلمة (رجّال -> ريّال).",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 45,
        phrase = "شحالك",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.OMAN),
        correctMeaning = "كيف حالك وما أخبارك؟",
        wrongMeanings = listOf(
            "أين مكان عملك الجديد؟",
            "ما نوع هاتفك المحمول؟",
            "متى موعد الغداء اليوم؟"
        ),
        exampleSentence = "مرحبا الساع! شحالك وشحال الأهل؟",
        funExplanation = "التحية الإماراتية الدافئة الأشهر، وغالباً تأتي بعد عبارة الترحيب (مرحبا الساع).",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 46,
        phrase = "كشخة",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.BAHRAIN, GulfCountry.QATAR, GulfCountry.SAUDI, GulfCountry.OMAN),
        correctMeaning = "أناقة وجمال المظهر أو المبالغة فيه بمرح",
        wrongMeanings = listOf(
            "التعب الشديد بعد العمل",
            "الجلوس في مكان مظلم",
            "تأجيل الموعد للأسبوع القادم"
        ),
        exampleSentence = "ما شاء الله شو هالكشخة اليوم، عندك عزيمة؟",
        funExplanation = "من أكثر الكلمات انتشاراً في دول الخليج الست لوصف الأناقة اللافتة!",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 47,
        phrase = "سيدة",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.QATAR, GulfCountry.KUWAIT),
        correctMeaning = "إلى الأمام مباشرة دون انعطاف",
        wrongMeanings = listOf(
            "انعطف نحو اليسار فوراً",
            "توقف عند أول تقاطع",
            "ارجع إلى نقطة البداية"
        ),
        exampleSentence = "روح سيدة لين الدوار وبعدين لف يمين.",
        funExplanation = "أهم كلمة يجب أن تعرفها عندما تسأل عن الطريق في الخليج!",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 48,
        phrase = "ملاس",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.QATAR, GulfCountry.OMAN),
        correctMeaning = "مغرفة الطعام الكبيرة المثقبة أو المسطحة للرز",
        wrongMeanings = listOf(
            "ثوب خفيف لفصل الصيف",
            "خاتم فضي تقليدي",
            "مقعد خشبي في المطبخ"
        ),
        exampleSentence = "غرف العيش بالملاس وحطه في الصحن الكبير.",
        funExplanation = "أداة أساسية في كل مطبخ خليجي لسكب الأرز (العيش) دون تكسير حباته.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 49,
        phrase = "هود هود",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.OMAN, GulfCountry.BAHRAIN),
        correctMeaning = "استئذان تقليدي بصوت مسموع قبل دخول البيت",
        wrongMeanings = listOf(
            "نداء لبدء سباق الجري",
            "أغنية لتهدئة الأطفال قبل النوم",
            "تحذير من ارتفاع أمواج البحر"
        ),
        exampleSentence = "وصل الضيف عند الباب وقال: هود هود يا أهل البيت!",
        funExplanation = "تقليد خليجي راقٍ للاستئذان، ويرد أهل البيت عليه بكلمة (هدا هدا) ترحيباً.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 50,
        phrase = "فنان",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.OMAN, GulfCountry.QATAR),
        correctMeaning = "ممتاز ورائع ومبهر جداً",
        wrongMeanings = listOf(
            "رسام لوحات زيتية فقط",
            "عازف موسيقي محترف فقط",
            "شخص كثير السفر بالطائرة"
        ),
        exampleSentence = "هذا المطعم أكله فنان وأسعاره طيبة!",
        funExplanation = "في الإمارات وعُمان تُستخدم كلمة (فنان) لوصف أي شيء رائع من القهوة إلى الجو الجميل!",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 51,
        phrase = "زقرت",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.QATAR, GulfCountry.BAHRAIN, GulfCountry.KUWAIT),
        correctMeaning = "أنيق ومرتب وجذاب في هندامه",
        wrongMeanings = listOf(
            "مستعجل ومضغوط في العمل",
            "مشتت لا يجد مفاتيحه",
            "متواضع في لباسه اليومي"
        ),
        exampleSentence = "طالع زقرت بالغترة والعقال اليوم يا بوسعيد!",
        funExplanation = "تُقال للشخص المرتب ذي الإطلالة الجذابة والذوق الرفيع.",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 52,
        phrase = "مخرافة",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.OMAN),
        correctMeaning = "سلة من سعف النخيل لجني الرطب والتمر",
        wrongMeanings = listOf(
            "حكاية خيالية مخيفة للأطفال",
            "خيمة صغيرة للرحلات البرية",
            "سجادة ملونة للصلاة"
        ),
        exampleSentence = "شال المخرافة وراح النخل يخرف الرطب الطازج.",
        funExplanation = "من التراث الزراعي الأصيل للنخيل في الإمارات وعُمان، ويُجمع بها الرطب.",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),
    GulfPhrase(
        id = 53,
        phrase = "دختر",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.QATAR, GulfCountry.OMAN),
        correctMeaning = "الطبيب أو العيادة الطبية قديماً",
        wrongMeanings = listOf(
            "دفتر الحسابات اليومية",
            "سائق القارب الشراعي",
            "خباز الحي التقليدي"
        ),
        exampleSentence = "إذا زادت الكحة لازم تمر على الدختر يفحصك.",
        funExplanation = "كلمة قديمة محرفة من (Doctor) ما زال كبار السن في الخليج يرددونها بعفوية.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 54,
        phrase = "عوقه",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.OMAN),
        correctMeaning = "نقطة ضعفه أو الشيء الذي يؤثر فيه بشدة",
        wrongMeanings = listOf(
            "عقدته في ربط الحذاء",
            "سيارته ذات الدفع الرباعي",
            "هديته المفضلة في العيد"
        ),
        exampleSentence = "القهوة المختصة عوقه، ما يقدر يقاوم ريحتها!",
        funExplanation = "تعبير إماراتي طريف يعني (نقطة الضعف المحببة) أو الوجع الذي يشتاق له الشخص.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 55,
        phrase = "يتنقى",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.BAHRAIN, GulfCountry.QATAR, GulfCountry.SAUDI),
        correctMeaning = "يختار بعناية ودقة ما يعجبه",
        wrongMeanings = listOf(
            "يتوضأ للصلاة بسرعة",
            "ينظف السجاد بالماء",
            "يقفز فوق الحواجز"
        ),
        exampleSentence = "صار له ساعة يتنقى أحسن حبات الرطب من الصندوق!",
        funExplanation = "فعل خليجي لطيف يصف الانتقاء الدقيق لأفضل قطعة أو ثمرة.",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 56,
        phrase = "خرّيف",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.OMAN),
        correctMeaning = "موسم جني الرطب، أو الشخص الذي يبالغ في القصص",
        wrongMeanings = listOf(
            "فصل تساقط أوراق الأشجار",
            "طائر مهاجر يأتي شتاءً",
            "نوع من التوابل الحارة"
        ),
        exampleSentence = "بدا وقت الخرّيف والنخل امتلأ بالرطب الأصفر.",
        funExplanation = "في الإمارات وعُمان الخرّيف هو موسم خرف الرطب من النخيل، ولها معنى هزلي للقصص المبالغ فيها!",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),
    GulfPhrase(
        id = 57,
        phrase = "غادي",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.OMAN),
        correctMeaning = "أصبح أو صار على حال معينة",
        wrongMeanings = listOf(
            "غادر المكان دون وداع",
            "متأخر عن موعده الصباحي",
            "مختفٍ خلف الأشجار"
        ),
        exampleSentence = "ما شاء الله الجو اليوم غادي بارد ومنعش!",
        funExplanation = "كلمة تراثية جميلة ما زالت حية في لهجة الإمارات وعُمان بمعنى (أصبح/صار).",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 58,
        phrase = "سالفة ما تسوى",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.BAHRAIN, GulfCountry.QATAR),
        correctMeaning = "موضوع تافه لا يستحق كل هذا الجدل",
        wrongMeanings = listOf(
            "قصة مشوقة ومهمة للغاية",
            "صفقة تجارية رابحة",
            "مشكلة كبيرة تحتاج لحل عاجل"
        ),
        exampleSentence = "تزاعلتوا عشان من يجلس قدام؟ والله سالفة ما تسوى!",
        funExplanation = "تُقال لتهدئة الخلافات الطريفة بين الأصدقاء أو الإخوة.",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 59,
        phrase = "متفيّج",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.OMAN),
        correctMeaning = "متفرغ تماماً ورايق لأمر غير مستعجل",
        wrongMeanings = listOf(
            "مشغول جداً ومضغوط بالعمل",
            "جائع قبل موعد الإفطار",
            "متعب من السفر الطويل"
        ),
        exampleSentence = "حد يرتب مكتبه الساعة 2 الفجر؟ والله إنك متفيّج!",
        funExplanation = "تُقال بضحك لمن يفعل أمراً غريباً في وقت غير متوقع لأنه متفرغ البال!",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 60,
        phrase = "كندورة",
        country = GulfCountry.UAE,
        sharedCountries = listOf(GulfCountry.OMAN),
        correctMeaning = "الثوب التقليدي للرجل",
        wrongMeanings = listOf(
            "قبعة الصوف الشتوية",
            "عصا المشي التراثية",
            "الحذاء الجلدي الرسمي"
        ),
        exampleSentence = "فصّل كندورة بيضاء جديدة استعداداً للعيد.",
        funExplanation = "الاسم التقليدي للثوب الرجالي في الإمارات وعُمان (ويُطلق على الفستان الشعبي في دول أخرى).",
        difficulty = PhraseDifficulty.PRO
    ),

    // --- دولة الكويت (20 عبارة) ---
    GulfPhrase(
        id = 61,
        phrase = "حده",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.QATAR),
        correctMeaning = "جداً وبأقصى درجة ممكنة",
        wrongMeanings = listOf(
            "قليلاً وبشكل نادر",
            "ببطء وحذر شديد",
            "على حافة الطاولة"
        ),
        exampleSentence = "الفيلم اللي شفناه أمس حده يضحك!",
        funExplanation = "من أكثر الكلمات الكويتية استخداماً للتوكيد والمبالغة المحببة.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 62,
        phrase = "دعلة",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.BAHRAIN),
        correctMeaning = "شخص ثقيل الظل وعنيد يتعب من حوله بجداله",
        wrongMeanings = listOf(
            "المدلل الذي يحبه الجميع",
            "الشخص الكريم سريع الفزعة",
            "إبريق القهوة النحاسي"
        ),
        exampleSentence = "لا تدخل معاه بنقاش، ترى حده دعلة وما يقتنع!",
        funExplanation = "كلمة كويتية شهيرة لوصف الشخص المزعج الذي يصر على الجدال بلا فائدة.",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 63,
        phrase = "مليق",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.BAHRAIN),
        correctMeaning = "شخص يتظارف بدم ثقيل ونكاته لا تُضحك",
        wrongMeanings = listOf(
            "كوميدي محترف يضحك الجميع",
            "رياضي سريع في الجري",
            "شخص خجول قليل الكلام"
        ),
        exampleSentence = "وقف نكاتك البايخة، صرت وايد مليق اليوم!",
        funExplanation = "وصف طريف لمن يحاول إضحاك المجموعة بنكتة باردة جداً!",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 64,
        phrase = "شقردي",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.SAUDI),
        correctMeaning = "الشخص النشيط الشهم الذي يُعتمد عليه",
        wrongMeanings = listOf(
            "شخص متردد وكسول",
            "تاجر يبيع التوابل فقط",
            "لون من ألوان الصحراء"
        ),
        exampleSentence = "فهد شقردي، بأي وقت تطلبه يخدمك من عيونه.",
        funExplanation = "مدح خليجي رفيع للشخص المخلص، النشيط، وسريع الفزعة.",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 65,
        phrase = "سوالف",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.SAUDI, GulfCountry.QATAR, GulfCountry.BAHRAIN, GulfCountry.UAE, GulfCountry.OMAN),
        correctMeaning = "حكايات وأحاديث ومواضيع الدردشة",
        wrongMeanings = listOf(
            "سيارات السباق السريعة",
            "ملابس الشتاء الثقيلة",
            "أوقات الامتحانات النهائية"
        ),
        exampleSentence = "قعدتنا اليوم كلها سوالف وضحك لين نص الليل.",
        funExplanation = "كلمة تجمع الخليج كله في جلسات الديوانية والمجالس العامرة بالقصص.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 66,
        phrase = "خربوطي",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.BAHRAIN),
        correctMeaning = "شيء رديء الصنع أو غير منظم وبلا قيمة",
        wrongMeanings = listOf(
            "فاخر ومصنوع يدوياً بدقة",
            "خريطة قديمة للبحر",
            "نوع من الخبز المقرمش"
        ),
        exampleSentence = "لا تشتري الشاحن الرخيص هذا، شكله خربوطي وبيخرب بسرعة!",
        funExplanation = "وصف كوميدي لأي منتج أو خطة ضعيفة المستوى ولا يُعتمد عليها.",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 67,
        phrase = "ما عليه قاصر",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.QATAR, GulfCountry.SAUDI),
        correctMeaning = "بخير ونعمة وكامل لا ينقصه شيء",
        wrongMeanings = listOf(
            "عليه ديون كثيرة متراكمة",
            "قصر المسافة قبل الوصول",
            "توقف عن العمل فجأة"
        ),
        exampleSentence = "شلون الوالد؟ الحمد لله، طيب وما عليه قاصر.",
        funExplanation = "رد مهذب وراقٍ عند السؤال عن الأحوال أو عند الثناء على ضيافة أحدهم.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 68,
        phrase = "يطق رصيف",
        country = GulfCountry.KUWAIT,
        sharedCountries = emptyList(),
        correctMeaning = "ينتظر طويلاً بلا فائدة أو يتعطل عن مشواره",
        wrongMeanings = listOf(
            "يعمل في بناء الطرقات",
            "يمشي رياضة الصباح بنشاط",
            "يقفز فوق الرصيف بمهارة"
        ),
        exampleSentence = "تأخرت الطيارة أربع ساعات وخلتنا نطق رصيف بالمطار!",
        funExplanation = "تشبيه كويتي مضحك لحالة الانتظار الطويل الممل أو الخروج بلا نتيجة.",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 69,
        phrase = "يبيله",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.QATAR),
        correctMeaning = "يحتاج إلى كذا أو يستحق أن يُفعل الآن",
        wrongMeanings = listOf(
            "يبتعد عنه بسرعة",
            "يرفض الفكرة تماماً",
            "يبني بيتاً جديداً"
        ),
        exampleSentence = "الجو اليوم غيم، والله يبيله شاي كرك عالبحر!",
        funExplanation = "الرد الكلاسيكي على أي اقتراح ممتع: (يبيله والله!).",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 70,
        phrase = "أولتي",
        country = GulfCountry.KUWAIT,
        sharedCountries = emptyList(),
        correctMeaning = "سابقاً أو قديماً في الزمن الماضي",
        wrongMeanings = listOf(
            "أول مرة في حياتي",
            "أدواتي الخاصة بالرسم",
            "أول الصباح الباكر"
        ),
        exampleSentence = "أولتي كانت الفريج هادية والكل يعرف جاره.",
        funExplanation = "تعبير كويتي تراثي أصيل يُستخدم عند استذكار أيام الطيبين والماضي الجميل.",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),
    GulfPhrase(
        id = 71,
        phrase = "صج",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.QATAR),
        correctMeaning = "حقاً؟ أو صدقاً؟",
        wrongMeanings = listOf(
            "ضجيج مرتفع في الشارع",
            "كذب واضح لا يُصدق",
            "وقت الظهيرة الحار"
        ),
        exampleSentence = "صج باجر إجازة رسمية ولا قاعد تتغشمر؟",
        funExplanation = "تُقلب الدال إلى جيم فارسية/خليجية (صدق -> صج)، وهي ركن أساسي في الدردشة اليومية.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 72,
        phrase = "طماشة",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.QATAR),
        correctMeaning = "مشهد مضحك أو موقف يستحق الفرجة والتسلية",
        wrongMeanings = listOf(
            "حبة طماطم طازجة",
            "وسادة محشوة بالريش",
            "لعبة ورقية قديمة"
        ),
        exampleSentence = "يوم حاول يركب السكوتر طاح وصار طماشة للشباب!",
        funExplanation = "تُطلق على المواقف الكوميدية التي تتحول لفرجة تضحك الجميع.",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 73,
        phrase = "قرقيعان",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.QATAR, GulfCountry.SAUDI),
        correctMeaning = "احتفال شعبي للأطفال في منتصف رمضان لتوزيع الحلوى",
        wrongMeanings = listOf(
            "خبز مقرمش يُؤكل بالشتاء",
            "صوت دقات المطر على السقف",
            "مسابقة غوص لصيد اللؤلؤ"
        ),
        exampleSentence = "لبسوا الأطفال ملابس تراثية وراحوا يجمعون قرقيعان.",
        funExplanation = "أجمل عادة رمضانية تراثية في الكويت والبحرين وقطر والمنطقة الشرقية بالسعودية.",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 74,
        phrase = "مخروش",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.SAUDI),
        correctMeaning = "مضطرب ومستعجل ومتوتر بلا سبب مقنع",
        wrongMeanings = listOf(
            "هادئ البال ومبتسم دائماً",
            "مرتب في ملابسه الرسمية",
            "غارق في نوم عميق"
        ),
        exampleSentence = "هدي أعصابك، ليش مخروش كأن وراك طيارة؟",
        funExplanation = "وصف دقيق لمن يتحرك بتوتر وعجلة زائدة تربك من حوله.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 75,
        phrase = "بربس",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.SAUDI),
        correctMeaning = "أفسد العمل أو خلط الأمور بعشوائية",
        wrongMeanings = listOf(
            "أصلح الجهاز باحترافية",
            "نظم الحفل بأجمل صورة",
            "أشعل البخور في الديوانية"
        ),
        exampleSentence = "قلت له يطبخ الرز بس للأسف بربس الطبخة كلها!",
        funExplanation = "كلمة معبرة جداً عن إفساد شيء أو اللعب بالماء والطين قديماً.",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),
    GulfPhrase(
        id = 76,
        phrase = "لوع جبدي",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.BAHRAIN),
        correctMeaning = "أزعجني بشدة أو أثار اشمئزازي بكثرة التكرار",
        wrongMeanings = listOf(
            "أضحكني حتى دمعت عيناي",
            "أهداني عطراً فاخراً",
            "شجعني على مواصلة التمرين"
        ),
        exampleSentence = "لوع جبدي من كثر ما يعيد نفس الأغنية طول الطريق!",
        funExplanation = "كلمة كبد تُنطق (جبد)، والتعبير يصف الضيق الشديد من تكرار شيء مزعج.",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 77,
        phrase = "من صجك؟",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.QATAR),
        correctMeaning = "هل تتكلم بجدية أم تمزح؟",
        wrongMeanings = listOf(
            "من أين اشتريت هذه القهوة؟",
            "كم صديقاً دعوت للحفل؟",
            "هل أغلقت أنوار المنزل؟"
        ),
        exampleSentence = "من صجك نسيت جواز السفر وإحنا عند بوابة المطار؟!",
        funExplanation = "تُقال بنبرة دهشة كبيرة عند سماع خبر صادم أو موقف لا يُصدق.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 78,
        phrase = "كود",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.SAUDI),
        correctMeaning = "لعل وعسى، أو ربما يحدث الأمر",
        wrongMeanings = listOf(
            "رمز سري لفتح الهاتف",
            "كومة كبيرة من الحطب",
            "كوب زجاجي للشاي الساخن"
        ),
        exampleSentence = "نمر على المكتبة اليوم، كود نلقى الكتاب اللي ندوره.",
        funExplanation = "كلمة تراثية خليجية نادرة بمعنى (ربما / عسى أن)، ولا علاقة لها بالكود البرمجي!",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),
    GulfPhrase(
        id = 79,
        phrase = "چاي مخدر",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.QATAR),
        correctMeaning = "شاي مطبوخ بهدوء حتى يصبح ثقيلاً وغنياً بالنكهة",
        wrongMeanings = listOf(
            "شاي مثلج بالنعناع والليمون",
            "شاي بدون سكر تماماً",
            "شاي يُشرب في الصباح فقط"
        ),
        exampleSentence = "على هالجو الحلو ما يعدل المزاج إلا استكانة چاي مخدر!",
        funExplanation = "تخدير الشاي يعني تركه على نار هادئة جداً ليكتسب لوناً عنابياً ونكهة مركزة.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 80,
        phrase = "دش",
        country = GulfCountry.KUWAIT,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.QATAR),
        correctMeaning = "ادخل إلى المكان أو الغرفة",
        wrongMeanings = listOf(
            "اخرج مسرعاً من الباب",
            "اجلس في الحديقة الخارجية",
            "انتظرني عند البوابة"
        ),
        exampleSentence = "ليش واقف بره؟ دش الديوانية حياك الله!",
        funExplanation = "فعل أمر يومي شهير بمعنى (ادخل)، وتُستخدم أيضاً لبدء محادثة أو اجتماع.",
        difficulty = PhraseDifficulty.PRO
    )
)
