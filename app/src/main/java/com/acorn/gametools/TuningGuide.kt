package com.acorn.gametools

// Sharing slider definitions keeps both directions consistent across diagnoses.
internal enum class Slider(
    val chinese: String, val english: String,
    val up: String, val upEffect: String, val down: String, val downEffect: String,
    val classAssist: Boolean = false
) {
    GEAR("变速箱", "Gearbox",
        "调高 · 加长", "同挡能跑得更快。动力够时有助尾速，低速再加速可能变慢。",
        "调低 · 缩短", "低挡拉转更快。可能改善提速，也会更早升挡或碰到转速上限。"),
    TCS("牵引力控制", "Traction Control",
        "调高 · 加强", "加油打滑时更积极地限制动力，容易把车稳住。介入太多会拖慢提速。",
        "调低 · 减弱", "更直接地给出动力，抓地足时可能更快，抓地不足时更容易空转。", true),
    ABS("防抱死辅助", "ABS",
        "调高 · 加强", "重刹时更容易保持车轮滚动，给转向留出余地。",
        "调低 · 减弱", "刹车更依赖手动控制力度，踩得过重更容易锁轮滑行。", true),
    POWER("制动力", "Brake Power",
        "调高 · 增强", "相同输入能提供更强制动，轮胎抓得住时有机会缩短刹车距离。",
        "调低 · 减弱", "更容易控制重刹力度；抓地充足时可能需要更早刹车。"),
    BIAS("制动力分配", "Brake Balance",
        "提高前轴占比", "偏前通常能稳住车尾，但带刹入弯时车头可能往外推。",
        "降低前轴占比", "偏后可能让带刹入弯更容易转向，后轮也更容易滑。"),
    AERO("前后下压力分配", "Aero Distribution",
        "提高前轴占比", "高速时车头更愿意转进去，车尾可能变敏感。",
        "降低前轴占比", "高速时车尾通常更稳，长弯可能需要更早收油。"),
    FRONT_GRIP("前轮抓地", "Tire Grip Front",
        "调高 · 增强", "前轮更能守住路线，车头先滑时可能提高弯速。",
        "调低 · 减弱", "前轮更早滑开，通常会加重推头。"),
    REAR_GRIP("后轮抓地", "Tire Grip Rear",
        "调高 · 增强", "后轮更能守住路线，后驱车给油时也更容易把动力传到地面。",
        "调低 · 减弱", "车尾更容易转动，给油时也更容易甩出去。"),
    FRONT_ARB("前防倾杆", "ARB Front",
        "调高 · 调硬", "换向时前部侧倾更少，偏硬时车头可能在弯中向外推。",
        "调低 · 调软", "前轮更能顺应高低差，可能减轻推头，但变向时侧倾会增多。"),
    REAR_ARB("后防倾杆", "ARB Rear",
        "调高 · 调硬", "车尾跟随换向更积极；过硬时后轮更容易先滑。",
        "调低 · 调软", "车尾反应更温和，连续换向可能显得迟缓。"),
    FRONT_COMP("前悬挂压缩阻尼", "Susp Comp Front",
        "调高 · 调硬", "车头较能抵抗快速压缩，压上突起时冲击也更明显。",
        "调低 · 调软", "前轮较容易吸收路肩冲击，刹车点头可能更明显。"),
    REAR_COMP("后悬挂压缩阻尼", "Susp Comp Rear",
        "调高 · 调硬", "车尾较能抵抗快速压缩，压到凸起时可能向侧面跳。",
        "调低 · 调软", "后轮较容易吸收冲击，车尾在起伏处可能晃得更久。"),
    REAR_REB("后悬挂回弹阻尼", "Susp Reb Rear",
        "调高 · 增强", "抑制车尾受压后的反复弹跳。过强会让车轮跟不上连续起伏。",
        "调低 · 减弱", "后轮更容易伸展贴地，过弱时过坎后会反复起伏。")
}

internal enum class Direction { UP, DOWN }

internal data class Trial(
    val slider: Slider, val direction: Direction, val reason: String, val watch: String
) {
    val action get() = if (direction == Direction.UP) slider.up else slider.down
}

internal data class Symptom(
    val title: String, val check: String, val test: String, val trials: List<Trial>
)

internal data class Dimension(val title: String, val hint: String, val symptoms: List<Symptom>)

private fun Slider.raise(reason: String, watch: String) = Trial(this, Direction.UP, reason, watch)
private fun Slider.lower(reason: String, watch: String) = Trial(this, Direction.DOWN, reason, watch)

private val spinningExit = Symptom(
    "一给油车尾就滑，出弯提不起速",
    "在同一个慢弯渐进给油。若少给一点油反而更早提速，先处理后轮打滑。",
    "保持弯心速度一致，比出口固定路牌处的车速，同时数一下要反打几次。",
    listOf(
        Slider.REAR_GRIP.raise("如果此前降低过后轮抓地，先补回来一格，让后轮抓住路面。已在最高就跳过。", "观察车尾能否稳住，以及慢弯里车头会不会更难指向出口。"),
        Slider.TCS.raise("后轮仍在给油时空转，可让辅助早些介入，逐步找回可用的牵引力。", "看车稳住后是否还持续被压着动力。比较出口速度再决定是否保留。")
    )
)

private val unstableBraking = Symptom(
    "踩刹车时车尾开始左右摆",
    "先摆正车身再刹车，确认车尾在松刹车前就开始摆。",
    "从相同车速在同一标记处刹车，比较修方向的次数和减速距离。",
    listOf(
        Slider.BIAS.raise("把制动稍往前轮分，试着减轻后轮制动负担。以游戏里前轴比例为准。", "前轮负担会增加，注意带刹入弯是否更推头。"),
        Slider.ABS.raise("如果摆动伴随着车轮抱死，试着加强防抱死辅助。", "留意刹车距离和带刹转向是否同时改善。")
    )
)

private val fastPush = Symptom(
    "高速长弯守不住内线，车头往外推",
    "用稍低的入弯速度再跑一次。若总在恒定油门的弯中向外跑，再试调校。",
    "用相同速度进同一个长弯，记录能守住内线的最高弯速和出口速度。",
    listOf(
        Slider.FRONT_GRIP.raise("若前轮抓地调低过，先恢复一格。已经最高可直接试下一项。", "前轮不再先滑之后，观察车尾是否先开始动。"),
        Slider.AERO.raise("把下压力稍向前分配，让车头在高速长弯更愿意转入。", "再跑一个高速变向，确认车尾是否需要额外反打。")
    )
)

private val nervousAtSpeed = Symptom(
    "高速微调方向，车尾就甩出去",
    "先在平整路面用小幅转向复现。若只在加油或压路肩时发生，改选对应症状。",
    "相同速度轻转一次再回正，比较车尾摆动和随后长弯的最低速度。",
    listOf(
        Slider.AERO.lower("试着让下压力稍偏后，给高速变向留多一点后轮抓地余量。", "留意长弯是否开始推头，以及需要多收多少油。"),
        Slider.REAR_GRIP.raise("若曾降低后轮抓地，试着补回一格。", "车尾可能更稳，也可能使车头指向下一个弯心更慢。")
    )
)

internal val guide = listOf(
    Dimension("加速能力", "起步和出弯提速", listOf(
        Symptom("车轮没打滑，出弯却提速慢", "用相近速度出弯，回正后全油门。若转速升得慢且车轮没有空转，可以试齿比。",
            "在同一挡位、相同起速下加速到同一路牌，对比车速，再检查最长直道的尾速。",
            listOf(Slider.GEAR.lower("缩短一格，让发动机在这一段更容易拉起转速。", "低挡可能更容易打滑，尤其是带方向给油时。长直道也可能更早到转速上限。"))),
        spinningExit,
        Symptom("直线起步空转，转速升了车速没跟上", "固定发车位置和油门，观察车轮打滑与转速骤升是否同时发生。",
            "用同样起步方式比较到第一个路牌的用时，顺便观察车身跑偏。",
            listOf(Slider.TCS.raise("逐步增加介入，找到刚能抑制空转的位置。", "过强会限制动力，留意中段是否开始拖慢。"),
                Slider.GEAR.raise("若已用短齿比，且低挡仍容易空转，试着加长一格，让动力来得缓一些。", "抓地改善后，检查从滚动起步再加速是否变慢。")))
    )),
    Dimension("极速", "长直道的末段速度", listOf(
        Symptom("最高挡早早顶到转速上限", "在平直路上确认已经是最高挡，转速触顶，且前方还有一段直道。",
            "固定出直道前一弯的出口速度，关闭氮气、避开尾流，比较末端车速。",
            listOf(Slider.GEAR.raise("加长一格，给最高挡留出更多车速空间。若已经最长，记录当前上限即可。", "复查慢弯出口速度。齿比过长也可能导致最高挡拉不动。"))),
        Symptom("已经在最高挡，转速却一直拉不上去", "确认路面平坦、直道够长。比较同一辆车、同一套零件。",
            "从同一速度加速到直道末端，看最后一挡能否继续拉转，并比较实际尾速。",
            listOf(Slider.GEAR.lower("若最高挡太长，缩短一格可能提高这条直道上实际跑到的速度。", "留意更长直道上是否提早顶到转速上限。")))
    )),
    Dimension("制动能力", "刹车距离与控制", listOf(
        Symptom("直线刹车距离长，轮胎没有锁住", "固定入段速度和刹车点。若车轮已经抱死滑行，改试下面的抱死症状。",
            "从相同速度刹到同一目标速度，比较到达目标速度时的路面标记。",
            listOf(Slider.POWER.raise("若制动力还没到上限，增加一格，再量一次减速距离。", "多试一次带少量方向的制动，确认车轮没有更易锁住。"))),
        Symptom("重刹时锁轮，打方向也滑向前", "先减轻刹车力度。如果恢复转向时仍有足够制动距离，再排查抱死。",
            "在同一刹车点减速，比较能恢复转向的位置与刹车距离。",
            listOf(Slider.ABS.raise("加强辅助，试着在重刹时保留转向能力。", "观察是否能守住入弯线，同时检查减速距离。"),
                Slider.POWER.lower("若依然很容易锁轮，可降低制动力一格，增加可控余量。", "干燥直道上的刹车距离可能变长。"))),
        unstableBraking
    )),
    Dimension("弯中抓地力", "能守住路线的弯速", listOf(
        fastPush,
        Symptom("恒定油门过长弯，后轮先滑", "先排除突然加油、松油和路面起伏。留意是哪一端先向外滑。",
            "保持油门和线路一致，小幅提高弯速，比较开始侧滑时的速度。",
            listOf(Slider.REAR_GRIP.raise("后轮若未满，先增强一格，再找新的后轮抓地极限。", "可能变成前轮先滑。只有守住相同线路的速度提高，弯速才真的改善。"),
                Slider.REAR_ARB.lower("后轮抓地已满，仍在平整弯中先滑，可以试软一格后防倾杆。", "在随后的 S 弯比较车尾跟随是否变慢。")))
    )),
    Dimension("转向平衡", "车头先推或车尾先滑", listOf(
        Symptom("低速弯中，打了方向还是推头", "先早一点刹车，稳定油门通过弯心。只在高速出现就选高速长弯。",
            "在相同入弯速度下比较离弯心的距离，再看出弯时需要几次修正。",
            listOf(Slider.FRONT_GRIP.raise("若前轮抓地未满，先补一格，看看车头能否抓住内线。", "车头更能转入后，注意后轮是否接着滑开。"),
                Slider.FRONT_ARB.lower("车头在平整弯中仍持续向外推，可以试软一格前防倾杆。", "再跑一组连续弯，检查换向时车头是否慢半拍。"))),
        fastPush, spinningExit, unstableBraking
    )),
    Dimension("变向响应", "打方向后车身跟得多快", listOf(
        Symptom("连续 S 弯换边，车尾总慢半拍", "固定速度和转向点。先确定是换向慢，还是已经超出抓地极限。",
            "用相同节奏通过连续弯，比较第二个弯心的偏差和出弯修正次数。",
            listOf(Slider.REAR_ARB.raise("略调硬后防倾杆，试着让车尾更快跟上换边。", "后轮可能更早滑，补跑一次快速变向看看是否需要反打。"),
                Slider.FRONT_ARB.raise("若主要是车头侧倾后才响应，可单独试硬一格前防倾杆。", "弯中可能更推头，路肩上的冲击也可能更大。"))),
        nervousAtSpeed
    )),
    Dimension("车身稳定性", "高速与重刹时的摆动", listOf(nervousAtSpeed, unstableBraking, spinningExit)),
    Dimension("颠簸适应性", "压路肩和过坎后的贴地性", listOf(
        Symptom("前轮一压路肩，车头就被弹开", "在同一弯分别走平路和路肩，确认前轮压上突起时线路才开始跑偏。",
            "保持相同速度和切入角度，看压过同一段路肩后需要修几次方向。",
            listOf(Slider.FRONT_COMP.lower("试软一格前压缩，让前轮较容易吸收第一下冲击。", "重刹时车头可能更容易下沉，顺便复查刹车点。"),
                Slider.FRONT_ARB.lower("如果只在单侧前轮压路肩时弹开，再单独试软前防倾杆。", "在平整连续弯检查车头换向是否变慢。"))),
        Symptom("后轮刚碰到凸起，车尾就横跳", "分清是碰到凸起的第一下就跳，还是通过以后还在反复上下晃。",
            "以同样速度压过同一凸起，比较车尾横移距离和恢复给油的位置。",
            listOf(Slider.REAR_COMP.lower("略调软后压缩，试着让后轮吸收第一下冲击。", "检查随后加油时车尾是否起伏得更久。"),
                Slider.REAR_ARB.lower("若是单侧后轮压路肩才跳，可再试软后防倾杆。", "复查下一组连续弯，车尾可能没那么快跟上。"))),
        Symptom("过完一个坎，车尾还上下弹好几下", "找一个孤立的凸起，观察后轮落地后的第二下、第三下摆动。",
            "以同一速度过同一个坎，数车尾回稳前起伏几次，再跑一段连续小颠簸。",
            listOf(Slider.REAR_REB.raise("后轮落地后继续弹跳，试增一格后回弹阻尼，让车尾较快收住。", "连续小坎上若更容易失去贴地感，就退回原值。")))
    ))
)
