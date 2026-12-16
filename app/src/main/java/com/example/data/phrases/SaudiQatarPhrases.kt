package com.example.data.phrases

import com.example.model.GulfCountry
import com.example.model.GulfPhrase
import com.example.model.PhraseDifficulty

val saudiAndQatarPhrases: List<GulfPhrase> = listOf(
    // --- المملكة العربية السعودية (20 عبارة) ---
    GulfPhrase(
        id = 1,
        phrase = "قروشة",
        country = GulfCountry.SAUDI,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.BAHRAIN),
        correctMeaning = "إزعاج وفوضى وكثرة حركة بلا فائدة",
        wrongMeanings = listOf(
            "شراء أغراض كثيرة من السوق",
            "جلسة شاي هادئة بعد العصر",
            "نوع من الحلويات الشعبية المقرمشة"
        ),
        exampleSentence = "يا ولد لا تسوي لنا قروشة في المجلس!",
        funExplanation = "تُقال عندما يكثر الضجيج أو التعقيد في موضوع بسيط، وتُستخدم أيضاً في الكويت والبحرين.",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 2,
        phrase = "هياط",
        country = GulfCountry.SAUDI,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.QATAR),
        correctMeaning = "المبالغة والتفاخر الزائد عن حده",
        wrongMeanings = listOf(
            "المشي لمسافات طويلة في البر",
            "إعداد القهوة العربية بالهيل",
            "التأخر عن الموعد المتفق عليه"
        ),
        exampleSentence = "خف علينا من الهياط، كلنا نعرف إن سيارتك مستأجرة!",
        funExplanation = "من أشهر الكلمات الشبابية المرحة، وتُقال لصديقك حين يبالغ في استعراض قدراته أو أمواله.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 3,
        phrase = "زرف",
        country = GulfCountry.SAUDI,
        sharedCountries = emptyList(),
        correctMeaning = "أخذ شيء خلسة أو سرقته بطريقة طريفة",
        wrongMeanings = listOf(
            "دفع الفاتورة عن الجميع",
            "تنظيف الغرفة بسرعة فائقة",
            "إلقاء نكتة لم يفهمها أحد"
        ),
        exampleSentence = "من اللي زرف شاحن جوالي من فوق الطاولة؟",
        funExplanation = "غالباً تُقال بين الأصدقاء بروح الدعابة عند اختفاء الشاحن أو الولاعة أو قطعة البطاطس الأخيرة!",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 4,
        phrase = "مفهي",
        country = GulfCountry.SAUDI,
        sharedCountries = listOf(GulfCountry.KUWAIT),
        correctMeaning = "سارح الذهن وغير منتبه لما يدور حوله",
        wrongMeanings = listOf(
            "سريع البديهة ولماح جداً",
            "جائع ولم يأكل منذ الصباح",
            "متأنق في ملابسه الرسمية"
        ),
        exampleSentence = "أكلمك لي ساعة وأنت مفهي تطالع الجوال!",
        funExplanation = "وصف طريف للحظة الشرود التام عندما ينظر الشخص إليك وعقله في مكان آخر تماماً.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 5,
        phrase = "دحدر",
        country = GulfCountry.SAUDI,
        sharedCountries = emptyList(),
        correctMeaning = "نزل بسرعة أو انحدر إلى الأسفل",
        wrongMeanings = listOf(
            "صعد إلى أعلى الجبل",
            "انتظر طويلاً عند الإشارة",
            "سافر بالقطار ليلاً"
        ),
        exampleSentence = "السيارة دحدرت مع النزلة والكل صار يضحك!",
        funExplanation = "تُستخدم للنزول السريع من مرتفع، وأحياناً مجازاً عند تراجع المستوى أو الحماس.",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 6,
        phrase = "ازهلها",
        country = GulfCountry.SAUDI,
        sharedCountries = listOf(GulfCountry.QATAR, GulfCountry.KUWAIT),
        correctMeaning = "اترك المهمة عليّ ولا تقلق أبداً",
        wrongMeanings = listOf(
            "انسَ الموضوع ولا تفتحه مجدداً",
            "اطلب المساعدة من شخص آخر",
            "أغلق الباب قبل المغادرة"
        ),
        exampleSentence = "تبي حجز المطعم الليلة؟ ازهلها، أنا أضبطك!",
        funExplanation = "كلمة فزعة وثقة خليجية أصيلة، معناها أن صاحبك سيتكفل بالأمر كاملاً.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 7,
        phrase = "مطفي النور",
        country = GulfCountry.SAUDI,
        sharedCountries = emptyList(),
        correctMeaning = "يتصرف باندفاع دون انتباه أو فهم للموقف",
        wrongMeanings = listOf(
            "ينام باكراً كل ليلة",
            "يوفر في فاتورة الكهرباء",
            "يقود السيارة بحذر شديد"
        ),
        exampleSentence = "دخل علينا مطفي النور وخرب المفاجأة قبل ما تبدأ!",
        funExplanation = "تشبيه كوميدي لمن يدخل في نقاش أو موقف بسرعة الصاروخ دون أن يقرأ الأجواء.",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 8,
        phrase = "طفران",
        country = GulfCountry.SAUDI,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.BAHRAIN),
        correctMeaning = "مفلس ولا يملك نقوداً حالياً",
        wrongMeanings = listOf(
            "فرحان ومبسوط للغاية",
            "مشتاق للسفر والرحلات",
            "غاضب بسبب الزحام"
        ),
        exampleSentence = "آخر الشهر والكل طفران، خلنا نجلس في البيت!",
        funExplanation = "عبارة معروفة نهاية كل شهر عندما يتبخر الراتب قبل موعده!",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 9,
        phrase = "وش عنده؟",
        country = GulfCountry.SAUDI,
        sharedCountries = emptyList(),
        correctMeaning = "ما قصته أو لماذا يتصرف بهذا الأسلوب؟",
        wrongMeanings = listOf(
            "كم سعر البضاعة في متجره؟",
            "أين يسكن في المدينة؟",
            "متى سيعود من السفر؟"
        ),
        exampleSentence = "وش عنده اليوم لابس بدلة وكاشخ من الصبح؟",
        funExplanation = "تُقال بتعجب لطيف عندما يفاجئك أحدهم بتصرف غير معتاد أو أناقة زائدة.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 10,
        phrase = "سرا الليل",
        country = GulfCountry.SAUDI,
        sharedCountries = listOf(GulfCountry.KUWAIT),
        correctMeaning = "تأخر الوقت كثيراً وما زلنا في نفس السالفة",
        wrongMeanings = listOf(
            "أشرقت الشمس باكراً",
            "انطفأت الأنوار في الشارع",
            "انتهت المباراة بالتعادل"
        ),
        exampleSentence = "سرا الليل وحنا للحين نختار وش نتعشى!",
        funExplanation = "جملة مثالية للأصدقاء الذين يقضون ساعتين في اختيار مطعم ثم يطلبون نفس الطلب المعتاد!",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 11,
        phrase = "يتشرط",
        country = GulfCountry.SAUDI,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.BAHRAIN),
        correctMeaning = "يضع شروطاً كثيرة ومتعبة قبل الموافقة",
        wrongMeanings = listOf(
            "يشترك في نادٍ رياضي",
            "يقص الورق بالمقص",
            "يرتب الكتب على الرف"
        ),
        exampleSentence = "معزوم على العشاء وبس جالس يتشرط على الأصناف!",
        funExplanation = "تُقال لمن يُدعى إلى وجبة أو رحلة ثم يبدأ بطلب تفاصيل معقدة لا تنتهي.",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 12,
        phrase = "جحفل",
        country = GulfCountry.SAUDI,
        sharedCountries = listOf(GulfCountry.QATAR, GulfCountry.KUWAIT),
        correctMeaning = "فاجأ الخصم في اللحظة الأخيرة وقلب النتيجة",
        wrongMeanings = listOf(
            "أصلح إطار السيارة المثقوب",
            "تأخر عن الطائرة ساعة",
            "نسى مفتاح البيت بالداخل"
        ),
        exampleSentence = "سجل هدفاً في الدقيقة 95 وجحفل الفريق المنافس!",
        funExplanation = "مصطلح رياضي وشعبي شهير انطلق من ملاعب السعودية ليصف أي مفاجأة قاتلة في الثواني الأخيرة.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 13,
        phrase = "شاطح",
        country = GulfCountry.SAUDI,
        sharedCountries = emptyList(),
        correctMeaning = "خرج عن الموضوع تماماً أو أتى بفكرة غريبة",
        wrongMeanings = listOf(
            "سبح في البحر بمهارة",
            "وقف في مقدمة الصف",
            "أنهى عمله قبل الجميع"
        ),
        exampleSentence = "حنا نتكلم عن الدوام وأنت جاي بسؤال شاطح!",
        funExplanation = "تُطلق على من يطرح رأياً خارج السياق تماماً ويثير ضحك الجالسين.",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 14,
        phrase = "مهبول",
        country = GulfCountry.SAUDI,
        sharedCountries = listOf(GulfCountry.KUWAIT),
        correctMeaning = "متهور أو مجنون بتصرفاته المضحكة",
        wrongMeanings = listOf(
            "هادئ وخجول جداً",
            "حريص على القوانين بدقة",
            "متردد في كل قراراته"
        ),
        exampleSentence = "يا مهبول كيف تقفز في المسبح والجو برد؟",
        funExplanation = "تُقال غالباً بمحبة وضحك للصديق المغامر الذي لا يخاف من المقالب!",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 15,
        phrase = "يتلكع",
        country = GulfCountry.SAUDI,
        sharedCountries = listOf(GulfCountry.BAHRAIN),
        correctMeaning = "يتباطأ ويتكاسل عن إنجاز المطلوب عمداً",
        wrongMeanings = listOf(
            "يركض بسرعة نحو الهدف",
            "يتحدث بصوت مرتفع جداً",
            "ينظف الطاولة باهتمام"
        ),
        exampleSentence = "لا تتلكع في التجهيز ترانا تأخرنا على الموعد!",
        funExplanation = "كلمة دقيقة لوصف التباطؤ المقصود والمماطلة عندما تكون مستعجلاً.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 16,
        phrase = "مصمل",
        country = GulfCountry.SAUDI,
        sharedCountries = emptyList(),
        correctMeaning = "مُصرّ وعنيد على قراره ولن يتراجع",
        wrongMeanings = listOf(
            "متعب ويريد النوم فوراً",
            "خائف من تجربة شيء جديد",
            "مرتبك ولا يعرف الطريق"
        ),
        exampleSentence = "خلاص الرجال مصمل يسافر بالسيارة لوحده!",
        funExplanation = "تعبير سعودي قوي يدل على العزيمة الصلبة والثبات على الرأي مهما حاولت إقناعه.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 17,
        phrase = "هقوتي",
        country = GulfCountry.SAUDI,
        sharedCountries = listOf(GulfCountry.QATAR, GulfCountry.KUWAIT),
        correctMeaning = "ظني وتوقعي الشخصي للأمر",
        wrongMeanings = listOf(
            "وجبتي المفضلة في الشتاء",
            "هديتي التي اشتريتها لك",
            "طريقتي في إعداد القهوة"
        ),
        exampleSentence = "هقوتي إن المطر بينزل اليوم قبل المغرب.",
        funExplanation = "كلمة أصيلة من نجد والخليج وتعني التقدير والظن الحسن أو التوقع.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 18,
        phrase = "دبّج",
        country = GulfCountry.SAUDI,
        sharedCountries = emptyList(),
        correctMeaning = "سقط بقوة أو ركض مسرعاً بأقصى طاقته",
        wrongMeanings = listOf(
            "همس في أذن صاحبه",
            "قرأ كتاباً طويلاً بصمت",
            "رسم لوحة بالألوان المائية"
        ),
        exampleSentence = "أول ما شاف المطر دبّج راجع للسيارة!",
        funExplanation = "كلمة محلية معبرة تُستخدم للركض السريع أو الارتطام المفاجئ بالأرض.",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),
    GulfPhrase(
        id = 19,
        phrase = "مخمخ",
        country = GulfCountry.SAUDI,
        sharedCountries = listOf(GulfCountry.KUWAIT),
        correctMeaning = "فكّر بهدوء وروّق ليتقن العمل أو القرار",
        wrongMeanings = listOf(
            "غضب وصرخ في وجه الجميع",
            "تسرع في الإجابة دون تفكير",
            "نسى كل تفاصيل الرحلة"
        ),
        exampleSentence = "اشرب قهوتك ومخمخ على اللغز قبل ما تجاوب!",
        funExplanation = "مأخوذة من المخ، وتُقال عندما يحتاج الشخص لهدوء وتركيز مع كوب قهوة.",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 20,
        phrase = "شخمطة",
        country = GulfCountry.SAUDI,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.BAHRAIN),
        correctMeaning = "كتابة عشوائية أو خطوط غير مفهومة",
        wrongMeanings = listOf(
            "لوحة خط عربي متقنة جداً",
            "صوت الرعد في الصحراء",
            "وجبة تقليدية باللحم والأرز"
        ),
        exampleSentence = "خطك في الدفتر كله شخمطة ما ينفهم منه شيء!",
        funExplanation = "كلمة خفيفة الظل تصف الخربشة السريعة على الورق أو الخط غير الواضح.",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),

    // --- دولة قطر (20 عبارة) ---
    GulfPhrase(
        id = 21,
        phrase = "عيل",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.KUWAIT, GulfCountry.UAE),
        correctMeaning = "إذن، أو في هذه الحالة",
        wrongMeanings = listOf(
            "مستحيل ولن يحدث أبداً",
            "طعام ساخن جداً",
            "طريق طويل ومزدحم"
        ),
        exampleSentence = "ما تبي تروح السينما؟ عيل بنطلب عشاء في البيت!",
        funExplanation = "أداة ربط خليجية أساسية في قطر والبحرين والكويت والإمارات بمعنى (إذن/لذلك).",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 22,
        phrase = "غشمرة",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.BAHRAIN, GulfCountry.UAE),
        correctMeaning = "مزاح ودعابة لطيفة بين الأصدقاء",
        wrongMeanings = listOf(
            "غضب شديد وخصام طويل",
            "غبار وعاصفة رملية",
            "دعوة رسمية لحفل زفاف"
        ),
        exampleSentence = "لا تزعل ياخوي، ترى السالفة كلها غشمرة!",
        funExplanation = "كلمة خليجية محببة تُقال لتخفيف الموقف بعد المزاح الثقيل قليلاً.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 23,
        phrase = "يدنّن",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.BAHRAIN),
        correctMeaning = "رائع وجميل جداً أو لذيذ للغاية",
        wrongMeanings = listOf(
            "ثقيل الوزن وصعب الحمل",
            "بارد جداً ولا يُؤكل",
            "ممل ولا يثير الاهتمام"
        ),
        exampleSentence = "الكرك اللي سويته اليوم يدنّن ما شاء الله!",
        funExplanation = "وصف قطري وبحريني مبهج للإشادة بشيء جميل أو طعام شهي جداً.",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 24,
        phrase = "مقرود",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.BAHRAIN),
        correctMeaning = "قليل الحظ الذي تلاحقه المواقف العجيبة",
        wrongMeanings = listOf(
            "ثري ويملك سيارات فاخرة",
            "ذكي ويحل كل الألغاز",
            "محظوظ يفوز دائماً بالقرعة"
        ),
        exampleSentence = "كل ما غسل سيارته نزل مطر، والله إنه مقرود!",
        funExplanation = "تُقال بضحك وتعاطف لمن يعاكسه الحظ دائماً في أبسط الأمور اليومية.",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 25,
        phrase = "يتحلطم",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.BAHRAIN),
        correctMeaning = "يتذمر ويشتكي باستمرار دون توقف",
        wrongMeanings = listOf(
            "يغني بصوت عذب وجميل",
            "يحلم أثناء نومه العميق",
            "يضحك بصوت عالٍ في المجلس"
        ),
        exampleSentence = "من أول الرحلة وهو يتحلطم على الحر والزحمة!",
        funExplanation = "الحلطمة فن خليجي معروف يصف التذمر المستمر مع همهمة لطيفة أحياناً!",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 26,
        phrase = "خوش",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.BAHRAIN),
        correctMeaning = "ممتاز وجيد ورائع جداً",
        wrongMeanings = listOf(
            "سيئ ولا يُنصح به",
            "قديم ومكسور تماماً",
            "بعيد خارج المدينة"
        ),
        exampleSentence = "والله خوش فكرة، خلنا نروح سوق واقف الليلة!",
        funExplanation = "كلمة ثناء مشهورة في قطر والكويت والبحرين وتُسبق بها الأسماء للمدح (خوش ولد، خوش مكان).",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 27,
        phrase = "متخرّع",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.BAHRAIN),
        correctMeaning = "مندهش بشدة أو مفزوع ومصدوم",
        wrongMeanings = listOf(
            "مبتسم وهادئ الأعصاب",
            "مستعد للسباق الرياضي",
            "متكاسل عن أداء عمله"
        ),
        exampleSentence = "أول ما سمع صوت الباب متخرّع وطاح الكوب من يده!",
        funExplanation = "تُقال للشخص الذي يرتبك أو ينفزع بسرعة من مفاجأة بسيطة.",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 28,
        phrase = "توه الناس",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.BAHRAIN, GulfCountry.UAE, GulfCountry.SAUDI),
        correctMeaning = "ما زال الوقت مبكراً جداً على المغادرة",
        wrongMeanings = listOf(
            "تأخرنا كثيراً ويجب أن نركض",
            "المكان مزدحم بالزوار الآن",
            "انتهى الحفل وغادر الجميع"
        ),
        exampleSentence = "وين رايح توها الساعة 11 بالليل، توه الناس!",
        funExplanation = "عبارة كرم الضيافة في الخليج كله؛ مهما تأخر الوقت سيقول لك المضيف: توه الناس!",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 29,
        phrase = "بشتختة",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.KUWAIT),
        correctMeaning = "جهاز تشغيل الأسطوانات الموسيقية التراثي",
        wrongMeanings = listOf(
            "نوع من العباءات الشتوية الثقيلة",
            "حلوى خليجية بالزعفران والهيل",
            "أداة لصيد الأسماك في البحر"
        ),
        exampleSentence = "جدي كان عنده بشتختة قديمة يشغل عليها أغاني البحر.",
        funExplanation = "كلمة تراثية أصيلة في قطر والبحرين والكويت تُطلق على الغراموفون القديم.",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),
    GulfPhrase(
        id = 30,
        phrase = "حمسة",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.KUWAIT),
        correctMeaning = "تقليب البصل والبهارات في المقلاة لطهي وجبة سريعة",
        wrongMeanings = listOf(
            "سباق الهجن في الصحراء",
            "الجلوس تحت أشعة الشمس",
            "تنظيف الملابس التقليدية"
        ),
        exampleSentence = "ما في أطيب من حمسة بيض وطماط على الفطور!",
        funExplanation = "أشهر كلمة في المطبخ الخليجي! وتُقال مجازاً أحياناً عندما تشتعل المشاكل.",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 31,
        phrase = "مطفوق",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.SAUDI, GulfCountry.KUWAIT),
        correctMeaning = "متسرع وعجول يقع في الأخطاء لسرعته",
        wrongMeanings = listOf(
            "صبور وحكيم في تصرفاته",
            "متردد يأخذ وقتاً طويلاً",
            "صامت ولا يشارك في النقاش"
        ),
        exampleSentence = "اقرأ السؤال كامل يا مطفوق قبل لا تضغط الإجابة!",
        funExplanation = "تنطبق تماماً على اللاعب الذي يضغط الاختيار الأول قبل قراءة بقية الخيارات!",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 32,
        phrase = "دريشة",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.BAHRAIN, GulfCountry.UAE),
        correctMeaning = "النافذة أو الشباك في الغرفة",
        wrongMeanings = listOf(
            "السجادة الكبيرة في المجلس",
            "الباب الخلفي للحديقة",
            "إبريق الشاي المصنوع من النحاس"
        ),
        exampleSentence = "افتح الدريشة خل نسيم البحر يدخل الغرفة.",
        funExplanation = "من أجمل الكلمات التراثية المتداولة يومياً في قطر والكويت والبحرين والإمارات.",
        difficulty = PhraseDifficulty.BEGINNER
    ),
    GulfPhrase(
        id = 33,
        phrase = "سمردحة",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.BAHRAIN),
        correctMeaning = "فوضى عارمة ومكان بلا نظام أو رقابة",
        wrongMeanings = listOf(
            "حديقة منظمة ومزروعة بالورود",
            "أغنية تراثية تُغنى في الأعراس",
            "مسابقة شعرية سنوية كبرى"
        ),
        exampleSentence = "يوم غاب المدير صار المكتب سمردحة!",
        funExplanation = "كلمة نادرة ومرحة تصف الحالة التي يغيب فيها النظام تماماً.",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),
    GulfPhrase(
        id = 34,
        phrase = "متعومس",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.BAHRAIN),
        correctMeaning = "مرتبك ومشوش الذهن لا يدري ماذا يفعل",
        wrongMeanings = listOf(
            "مسترخٍ على شاطئ البحر",
            "متحمس للبدء بالمشروع",
            "فخور بنتيجته الممتازة"
        ),
        exampleSentence = "أول يوم في الاختبار كان متعومس ومو قادر يركز.",
        funExplanation = "كلمة قطرية وبحرينية عميقة تصف التشتت الذهني والارتباك قبل موقف مهم.",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    ),
    GulfPhrase(
        id = 35,
        phrase = "عيزان",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.UAE, GulfCountry.BAHRAIN),
        correctMeaning = "كسلان ولا يملك طاقة أو رغبة في الحركة",
        wrongMeanings = listOf(
            "نشيط ويستيقظ مع الفجر",
            "غاضب من تأخر صديقه",
            "شجاع يواجه الصعوبات"
        ),
        exampleSentence = "اليوم الجو بارد وعيزان أقوم أسوي لي شاي!",
        funExplanation = "في اللهجة القطرية والإماراتية والبحرينية تُقلب الجيم ياءً أحياناً (عجزان -> عيزان).",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 36,
        phrase = "صوغة",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.BAHRAIN, GulfCountry.UAE, GulfCountry.OMAN),
        correctMeaning = "هدية يجلبها المسافر لأهله عند عودته",
        wrongMeanings = listOf(
            "تذكرة السفر ذهاباً وإياباً",
            "وجبة تُقدم في الطائرة",
            "حقيبة الملابس الكبيرة"
        ),
        exampleSentence = "الحمد لله على السلامة، ها وين الصوغة؟",
        funExplanation = "سؤال إلزامي في كل بيت خليجي بمجرد عودة أي مسافر من رحلته!",
        difficulty = PhraseDifficulty.PRO
    ),
    GulfPhrase(
        id = 37,
        phrase = "يتطمش",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.KUWAIT),
        correctMeaning = "يتفرج ويستمتع بالمشاهدة دون أن يتدخل",
        wrongMeanings = listOf(
            "يبكي بحرقة على موقف حزين",
            "يصلح الأعطال المنزلية",
            "يتمرن في النادي الرياضي"
        ),
        exampleSentence = "الناس تحل المشكلة وهو جالس يتطمش ويضحك!",
        funExplanation = "وصف مرح لمن يكتفي بدور المتفرج المستمتع بالأحداث الدائرة أمامه.",
        difficulty = PhraseDifficulty.FUNNY
    ),
    GulfPhrase(
        id = 38,
        phrase = "دبّة",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.UAE, GulfCountry.BAHRAIN, GulfCountry.KUWAIT),
        correctMeaning = "صندوق السيارة الخلفي أو وعاء كبير لحفظ الماء",
        wrongMeanings = listOf(
            "ساعة اليد الذهبية",
            "الوسادة الصغيرة على الأريكة",
            "نظارة الشمس الرياضية"
        ),
        exampleSentence = "حط أغراض الكشتة كلها في دبّة السيارة.",
        funExplanation = "تُستخدم كثيراً في الخليج للإشارة لصندوق السيارة الخلفي أو أسطوانة الغاز.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 39,
        phrase = "ما يواطن",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.KUWAIT, GulfCountry.BAHRAIN),
        correctMeaning = "لا يطيق أو لا يحتمل شخصاً أو شيئاً معيناً",
        wrongMeanings = listOf(
            "يعيش في مدينة بعيدة",
            "يسافر كل صيف للخارج",
            "يحب المشاركة في كل مناسبة"
        ),
        exampleSentence = "أخوي ما يواطن الزحمة، يطلع قبل الموعد بساعتين!",
        funExplanation = "عبارة معبرة جداً عن النفور التام من شيء معين كالزحام أو الاستيقاظ الباكر.",
        difficulty = PhraseDifficulty.EXPERT
    ),
    GulfPhrase(
        id = 40,
        phrase = "مريوس",
        country = GulfCountry.QATAR,
        sharedCountries = listOf(GulfCountry.BAHRAIN, GulfCountry.KUWAIT),
        correctMeaning = "راجع إلى الخلف أو متراجع عن موقفه",
        wrongMeanings = listOf(
            "متقدم في الصف الأول",
            "مرتب ومنظم في أوراقه",
            "مريض ويحتاج للراحة"
        ),
        exampleSentence = "انتبه، هذاك السائق مريوس وما يشوف المراية!",
        funExplanation = "كلمة طريفة مشتقة قديماً من كلمة (Reverse) الإنجليزية للرجوع للخلف بالسيارة.",
        difficulty = PhraseDifficulty.IMPOSSIBLE
    )
)
