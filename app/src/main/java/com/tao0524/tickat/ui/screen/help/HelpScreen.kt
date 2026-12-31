package com.tao0524.tickat.ui.screen.help

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import android.content.Intent
import android.provider.Settings
import com.tao0524.tickat.ui.component.isFullScreenPermissionRequestable
import com.tao0524.tickat.ui.component.openFullScreenPermissionSettings
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ─── イラスト専用カラー（OnboardingScreenと統一） ───
private val IllustSurface     = Color(0xFF2B2930)
private val IllustPrimaryText = Color(0xFFFFFFFF)
private val IllustSecondText  = Color(0xFF9E9E9E)

private val Feature1Color = Color(0xFFBB86FC)
private val Feature2Color = Color(0xFF81D4FA)
private val Feature3Color = Color(0xFFA5D6A7)

// ─── データ定義 ───

private data class FeatureInfo(
    val title: String,
    val color: Color,
    val description: String
)

private val features = listOf(
    FeatureInfo(
        title = "スマートな時計表示",
        color = Feature1Color,
        description = "今のスケジュールと、次の予定の情報をホーム画面に表示します。表示形式はタスクごとにカウントダウン・時刻表示・非表示から選べます。"
    ),
    FeatureInfo(
        title = "タイミングを逃さない通知",
        color = Feature2Color,
        description = "スケジュールの開始時に、メモと一緒に通知でお知らせします。タイムブロックは終了時にも通知します。"
    ),
    FeatureInfo(
        title = "2つのタスクタイプ",
        color = Feature3Color,
        description = "「タイムブロック」で時間帯をウィジェットに表示、「リマインダー」で指定時刻に通知。どちらもウィジェットへの表示形式をタスクごとに設定できます。"
    )
)

private data class HelpItem(
    val title: String,
    val body: String,
    // true のとき、答えの下に「全画面通知の設定を開く」ボタンを出す
    val opensFullScreenSettings: Boolean = false
)

// ─── カスタマイズガイド ───

private data class GuideItem(
    val title: String,
    val emoji: String,
    val steps: List<String>
)

private val guideItems = listOf(
    GuideItem(
        title = "テーマを変える",
        emoji = "🎨",
        steps = listOf(
            "「表示設定」→「テーマ」を開く",
            "上部のタブでダーク・ライト・グラデーション・画像・カスタムを切り替え",
            "好みのテーマカードをタップして選択",
            "「カスタム」タブでは自分だけのオリジナルテーマを作成できます"
        )
    ),
    GuideItem(
        title = "背景をカスタマイズ",
        emoji = "🖼️",
        steps = listOf(
            "「表示設定」→「背景の種類」を開く",
            "透明・単色・線形/放射状グラデーション・画像から選択",
            "「画像」を選ぶと、端末の写真やギャラリーから好きな画像を背景に設定できます",
            "「カラー」セクションで背景色や透明度を調整"
        )
    ),
    GuideItem(
        title = "フォントを変える",
        emoji = "🔤",
        steps = listOf(
            "「表示設定」→「フォント」を開く",
            "フォントファミリー（Roboto、Orbitron、Caveat など24種類）を選択",
            "フォントウェイト（標準/太め）・斜体・テキストシャドウを設定",
            "「全体の大きさ」スライダーでウィジェット全体のサイズ感を調整",
            "「時刻のサイズ」「日付のサイズ」「メッセージのサイズ」でバランスを変えると、印象が大きく変化します（時刻と日付の両方を表示しているときは、片方を大きくするともう片方が小さくなります）",
            "12時間制ではAM/PMのサイズも調整可能。時刻との大きさの比率で左右のバランスが変わります",
            "ここはウィジェットの「顔」になる部分です。プレビューを見ながらいろいろ試してみてください！"
        )
    ),
    GuideItem(
        title = "色を変える",
        emoji = "🌈",
        steps = listOf(
            "「表示設定」→「カラー」を開く",
            "時刻のテキスト色・日付テキスト色・メッセージテキスト色を個別に設定",
            "12時間制の場合はAM/PMの色も設定可能"
        )
    ),
    GuideItem(
        title = "時刻表示を調整",
        emoji = "🕐",
        steps = listOf(
            "「表示設定」→「時刻」を開く",
            "24時間制/12時間制を選択",
            "秒数の表示ON/OFFを切り替え",
            "時刻にズレがある場合は「時刻の微調整」で補正"
        )
    ),
    GuideItem(
        title = "日付の表示形式",
        emoji = "📅",
        steps = listOf(
            "「表示設定」→「日付」を開く",
            "日付のフォーマット（例: 6月17日, 2026/06/17 など）を選択",
            "曜日のフォーマット（火, 火曜日 など）を選択"
        )
    ),
    GuideItem(
        title = "レイアウトを調整",
        emoji = "📐",
        steps = listOf(
            "「表示設定」→「レイアウト」を開く",
            "角丸スタイル：Pill（全丸）・Rounded・Soft・Square（四角）の4種から選択",
            "スライダーで角の丸みを細かく微調整できます",
            "「スケジュール名を表示」「次の予定を表示」「次のアラームを表示」で、メッセージに出すものを選べます（出るのは1つだけで、この順に優先）",
            "「コンパクトな背景」でウィジェットの縦幅を詰めることもできます"
        )
    ),
    GuideItem(
        title = "通知の設定",
        emoji = "🔔",
        steps = listOfNotNull(
            "トップ画面の⚙アイコンを押すと「設定」が開きます",
            "「設定」→「通知」で選べます（選んだらすぐ保存されます）",
            "「スケジュール開始時の表示」と「スケジュール終了時の表示」で、それぞれ「全画面」「通知」「OFF」から選べます（終了時の表示はタイムブロックだけ）",
            "全画面：画面全体で表示",
            "スマホを使っているときは、全画面ではなく、画面のいちばん上に通知が出ます（「止める」ボタン付き。通知を押すと全画面の画面が開きます）",
            // Android 13 以下では許可が自動で与えられるので、Android 14 以上だけ出す
            if (isFullScreenPermissionRequestable()) "画面が真っ暗なときやロック画面のときにも全画面で出すには、スマホの設定で「全画面通知」の許可が必要です（「よくある質問」に手順があります）" else null,
            "通知：バナー通知のみ",
            "OFF：通知を表示しない",
            "「開始の通知音」と「終了の通知音」は、それぞれ端末の着信音・通知音から選べます",
            "終了の通知音と再生時間は、自分で選ぶまでは開始と同じです",
            "再生時間は3秒・5秒・10秒・15秒・30秒から選べます"
        )
    ),
    GuideItem(
        title = "複数ウィジェットの管理",
        emoji = "🔧",
        steps = listOf(
            "ホーム画面にTickAtウィジェットを複数配置できます",
            "トップ画面の⚙アイコン →「ウィジェット設定」でウィジェット一覧を表示",
            "各ウィジェットをタップすると個別の表示設定画面が開きます",
            "ウィジェットごとに異なるテーマ・色・フォントを設定可能"
        )
    )
)

// ─── よくある質問 ───

private val faqItems = listOfNotNull(
    HelpItem(
        title = "ウィジェットの追加方法",
        body  = """
ホーム画面を長押しする
→「ウィジェット」をタップする
→「TickAt」を選んで配置する

一部の機種では「Android ウィジェット」の中に表示される場合があります。

配置した直後に「タップして開始」と出たときは、ウィジェットをタップしてください。アプリが開き、ウィジェットに時刻が表示されます。
        """.trimIndent()
    ),
    HelpItem(
        title = "複数ウィジェットを配置したい",
        body  = """
ホーム画面にTickAtウィジェットを何個でも配置できます。

それぞれのウィジェットに異なるテーマや色、フォントを設定できるので、用途や気分に合わせてカスタマイズを楽しめます。

設定はトップ画面の⚙アイコン →「ウィジェット設定」でウィジェット一覧を開き、変更したいウィジェットをタップしてください。
        """.trimIndent()
    ),
    HelpItem(
        title = "タイムブロックとリマインダーの違い",
        body  = """
「タイムブロック」は開始〜終了時間があり、ウィジェットに現在のスケジュール名と時間帯が表示されます。

「リマインダー」は指定時刻に通知でお知らせします。タスク編集画面の「ウィジェット表示」設定で、ウィジェットにも表示できます。
        """.trimIndent()
    ),
    HelpItem(
        title = "決まった曜日だけに繰り返したい",
        body  = """
予定を作るか、予定を押して開くと出る画面の「繰り返し」で「曜日を選ぶ」を押し、その下の「月」〜「日」のボタンから曜日を押してください（いくつでも選べます）。「毎日」「平日」を押すと、曜日がまとめて選ばれます。

ボタンの下に、次にお知らせする日時が出ます。曜日を1つも選ばないと「保存」は押せません。

選んだ曜日だけ通知し、ウィジェットにも表示します。
        """.trimIndent()
    ),
    HelpItem(
        title = "予定を消さずに止めたい",
        body  = """
トップ画面の予定の右端のスイッチを押すと、オフになります（押した瞬間に保存されます）。

オフの予定は「オフの予定」の下に移り、通知もウィジェットへの表示もしません。もう一度押すとオンに戻ります。

消したいときは、予定を長押しして「削除」を押してください。

「1回のみ」の予定は、自動でオフになります。リマインダーは開始の時刻に、タイムブロックは終了の時刻にオフになります。
        """.trimIndent()
    ),
    HelpItem(
        title = "「繰り返す曜日を選んでください」と出た",
        body  = """
前の版の「週1回」の予定は、曜日を覚えていませんでした。新しい版では曜日を選べるようになったので、その予定の曜日を選んでください。

選ぶまでは、その予定は通知せず、ウィジェットにも表示しません。曜日を1つ以上押して「OK」を押すと閉じます。

曜日はあとから、予定を押して開く画面で変えられます。
        """.trimIndent()
    ),
    HelpItem(
        title = "アラーム時刻が表示されない",
        body  = """
以下を確認してください:

① 「表示設定」で「次のアラームを表示」がONになっているか
② 時計アプリでアラームがセットされているか
③ メッセージに出るのは1つだけです。進行中のスケジュール（「スケジュール名を表示」がON）や次の予定（「次の予定を表示」がON）があるときは、そちらが優先されます

カレンダーのお知らせなど、時計アプリ以外が登録したものは表示しません。

対応していないアラームアプリの時刻は表示されません。その場合は、Google 時計アプリ（Google Play から無料）でアラームをセットしてください。
        """.trimIndent()
    ),
    HelpItem(
        title = "フォントサイズを変えたい",
        body  = """
「表示設定」→「フォント」を開くと、下のほうに「時刻のサイズ」「日付のサイズ」「メッセージのサイズ」があります（12時間制のときは「AM/PMのサイズ」もあります）。押すと開く画面の「−」「＋」で大きさを変えられます。

時刻と日付の両方を表示しているときは、時刻を大きくすると日付が小さくなり、日付を大きくすると時刻が小さくなります。AM/PMを大きくすると、時刻の数字は小さくなります。

時刻・日付・メッセージは、ウィジェットの横幅に入りきらないときは、入る大きさまで小さくなります。そのため、横幅いっぱいのときは、サイズを大きくしても見た目が変わらないことがあります。メッセージが小さくなりすぎるときは、予定の名前の終わりを「…」で省きます（「まで あと◯分」などの時間の部分は省きません）。

プレビューで確かめて「OK」を押し、最後に「保存」を押してください。
        """.trimIndent()
    ),
    HelpItem(
        title = "「編集前に戻す」と「初期状態に戻す」の違い",
        body  = """
「編集前に戻す」は、今の編集内容を取り消して、最後に保存した状態に戻します。

「ウィジェットを初期状態に戻す」は、表示設定のいちばん下にあります。押すと、色・背景・フォントなどが最初の状態になります。「保存」を押すと確定し、保存する前なら「編集前に戻す」で取り消せます。

ほかのウィジェットと、「設定」の画面のアプリテーマ・通知は変わりません。
        """.trimIndent()
    ),
    HelpItem(
        title = "通知音を変えたのに他のアプリの音が変わらない",
        body  = """
TickAtの通知音設定は、TickAtのタスク通知にのみ適用されます。

端末の時計アプリのアラーム音や、他のアプリの通知音には影響しません。それぞれのアプリで個別に設定してください。
        """.trimIndent()
    ),
    // Android 13 以下では許可が自動で与えられるので、Android 14 以上だけ出す
    if (isFullScreenPermissionRequestable()) HelpItem(
        title = "「全画面」を選んだのに、画面が真っ暗なときに全画面で出ない",
        body  = """
画面が真っ暗なときやロック画面のときにも全画面で出すには、スマホの設定で「全画面通知」の許可が必要です。

下の「全画面通知の設定を開く」を押すと、TickAt の「全画面通知」の画面が開きます。「このアプリからの全画面通知を許可する」をオンにしてください。

許可しない場合、画面が真っ暗なときは、全画面では出ず、音だけでお知らせします。スマホを使っているときは、画面のいちばん上に、通知が出ます（「止める」ボタン付き）。

※ 画面の名前は機種によって異なる場合があります。
        """.trimIndent(),
        opensFullScreenSettings = true
    ) else null,
    HelpItem(
        title = "「全画面」を選んだのに、スマホを使っているときは全画面で出ない",
        body  = """
スマホを使っているとき（ロックを解除して画面を見ているとき）は、Android の決まりで、全画面ではなく、画面のいちばん上に通知が出ます。全画面通知の許可があっても同じです。

通知の「止める」を押すと、音が止まります。通知そのものを押すと、全画面の画面が開きます。

画面が真っ暗なときやロック画面のときは、全画面で出ます。
        """.trimIndent() +
            // Android 14 以上は「全画面通知」の許可が要るので、ひとつ上の質問へ案内する
            (if (isFullScreenPermissionRequestable()) "（「全画面通知」の許可が必要です。ひとつ上の質問に手順があります）" else "")
    ),
    HelpItem(
        title = "背景が透明にならない",
        body  = """
「表示設定」→「背景の種類」で「透明」を選択してください。

テーマで選んだ背景色は「背景の種類」の設定で上書きされます。透明にしたい場合は「テーマ」ではなく「背景の種類」で設定します。
        """.trimIndent()
    )
)

// ─── 困ったときは ───

private val troubleshootItems = listOf(
    HelpItem(
        title = "ウィジェットが更新されない",
        body  = """
バッテリー最適化が有効になっていると、時刻の更新が止まることがあります。

設定 → アプリ → TickAt → バッテリー（またはバッテリー詳細）→「制限なし」に変更してください。

機種によって表示名が異なる場合があります。「制限なし」に相当する設定を選んでください。
        """.trimIndent()
    ),
    HelpItem(
        title = "スケジュールが表示されない",
        body  = """
以下を確認してください:

① スケジュールが登録されているか
② 「スケジュール名を表示」がONになっているか
③ 「次の予定を表示」がONになっているか

ウィジェットには現在進行中の「タイムブロック」か、次の予定へのカウントダウンが表示されます。
        """.trimIndent()
    ),
    HelpItem(
        title = "再起動後にウィジェットが真っ黒になる",
        body  = """
端末のバッテリーセーバー（省エネ設定）が有効になっていると、再起動後にウィジェットが表示されないことがあります。

特に Xiaomi / POCO / Redmi 端末（HyperOS / MIUI）では、再起動のたびにバッテリー制限が自動的にオンに戻る場合があります。

以下の設定を確認してください:

① 設定 → アプリ → TickAt → バッテリー →「制限なし」に変更
② 下の「バッテリー最適化の設定を開く」ボタンから直接設定できます

※ ウィジェットをタップするか、アプリアイコンから開くだけでも復帰します。
        """.trimIndent()
    ),
    HelpItem(
        title = "時刻がずれている",
        body  = """
「表示設定」→「時刻」→「時刻の微調整」で補正できます。

インターネット上の正確な時刻（協定世界時：UTC）を基準にして調整してください。
        """.trimIndent()
    )
)

// ─── 端末固有の問題 ───

private val deviceIssueItems = listOf(
    HelpItem(
        title = "アラーム時刻が正しく表示されない",
        body  = """
【セットしたアラームの時刻が出ないとき】
TickAtがスマートフォンから受け取れるのは、いちばん早い1件だけです。カレンダーのお知らせなど、時計アプリ以外が登録したもののほうが早いと、その時刻を過ぎるまで、セットしたアラームの時刻は表示されません。

【セットした時刻と違うとき】
最初から入っている時計アプリが、アラームの時刻を正しく伝えないことがあります。Google 時計アプリ（Google Play から無料）に切り替えると改善される場合があります。

【0:00ちょうどのアラーム】
0:00ちょうどのアラームは表示されません。一部の機種で、セットしていない0:00のアラームが登録されることがあるためです。
        """.trimIndent()
    ),
    HelpItem(
        title = "ウィジェットがバックグラウンドで停止する",
        body  = """
一部のメーカー（Xiaomi、Samsung、OPPO など）は、バッテリー節約のためにアプリのバックグラウンド動作を強制的に停止させることがあります。

以下の設定を確認してください:

① 設定 → アプリ → TickAt → バッテリー →「制限なし」に変更
② 自動起動（オートスタート）の許可を有効にする
③ タスク一覧で TickAt を「ロック」する（スワイプで消えないようにする）

※ 設定の名称や場所は機種によって異なります。
        """.trimIndent()
    ),
    HelpItem(
        title = "OS アップデート後に設定がリセットされる",
        body  = """
一部の端末では、OS のアップデート後にバッテリー最適化の設定が初期状態に戻ることがあります。

アップデート後にウィジェットの動作がおかしくなった場合は、バッテリーや自動起動の設定をもう一度確認してください。
        """.trimIndent()
    )
)

// ─── メイン画面 ───

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "使い方ガイド",
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "戻る",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        val faqExpandedStates = remember { mutableStateListOf(*Array(faqItems.size) { false }) }
        val troubleExpandedStates = remember { mutableStateListOf(*Array(troubleshootItems.size) { false }) }
        val deviceIssueExpandedStates = remember { mutableStateListOf(*Array(deviceIssueItems.size) { false }) }
        val guideExpandedStates = remember { mutableStateListOf(*Array(guideItems.size) { false }) }
        val uriHandler = LocalUriHandler.current
        val context = LocalContext.current

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // ── セクション1：TickAtの3つの機能 ──
            Text(
                text = "TickAtの3つの機能",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "毎日のスケジュールを、3つの機能でサポートします。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 22.sp
            )
            Spacer(Modifier.height(16.dp))

            features.forEachIndexed { index, feature ->
                FeatureCard(feature = feature, index = index)
                if (index < features.size - 1) {
                    Spacer(Modifier.height(12.dp))
                }
            }

            Spacer(Modifier.height(32.dp))

            // ── セクション2：カスタマイズガイド ──
            Text(
                text = "カスタマイズガイド",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "ウィジェットの見た目を自分好みに設定できます。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 22.sp
            )
            Spacer(Modifier.height(12.dp))

            guideItems.forEachIndexed { index, guide ->
                GuideCard(
                    guide      = guide,
                    isExpanded = guideExpandedStates[index],
                    onToggle   = { guideExpandedStates[index] = !guideExpandedStates[index] }
                )
                if (index < guideItems.size - 1) {
                    Spacer(Modifier.height(8.dp))
                }
            }

            Spacer(Modifier.height(32.dp))

            // ── セクション3：よくある質問 ──
            Text(
                text = "よくある質問",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(8.dp))

            faqItems.forEachIndexed { index, item ->
                FaqSection(
                    title       = item.title,
                    body        = item.body,
                    isExpanded  = faqExpandedStates[index],
                    onToggle    = { faqExpandedStates[index] = !faqExpandedStates[index] },
                    actionLabel = if (item.opensFullScreenSettings) "🔔  全画面通知の設定を開く" else null,
                    onAction    = { openFullScreenPermissionSettings(context) }
                )
            }

            Spacer(Modifier.height(32.dp))

            // ── セクション4：困ったときは ──
            Text(
                text = "困ったときは",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(8.dp))

            troubleshootItems.forEachIndexed { index, item ->
                FaqSection(
                    title      = item.title,
                    body       = item.body,
                    isExpanded = troubleExpandedStates[index],
                    onToggle   = { troubleExpandedStates[index] = !troubleExpandedStates[index] }
                )
            }

            Spacer(Modifier.height(32.dp))

            // ── セクション5：端末固有の問題について ──
            Text(
                text = "端末固有の問題について",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "一部のスマートフォンメーカーは、バッテリー節約のために独自の制限を設けています。TickAtの動作に影響が出る場合は、以下を参考にしてください。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 22.sp
            )
            Spacer(Modifier.height(8.dp))

            deviceIssueItems.forEachIndexed { index, item ->
                FaqSection(
                    title      = item.title,
                    body       = item.body,
                    isExpanded = deviceIssueExpandedStates[index],
                    onToggle   = { deviceIssueExpandedStates[index] = !deviceIssueExpandedStates[index] }
                )
            }

            Spacer(Modifier.height(16.dp))

            // ── バッテリー最適化設定ボタン ──
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        context.startActivity(
                            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                        )
                    },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                )
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Text(
                        text = "⚡  バッテリー最適化の設定を開く",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "一覧から TickAt を探し、「最適化しない」に変更してください。再起動後もウィジェットが正常に表示されるようになります。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 22.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── 外部リンクカード ──
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { uriHandler.openUri("https://dontkillmyapp.com") },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Text(
                        text = "🔗  お使いの端末の詳しい設定方法",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "dontkillmyapp.com でメーカー名を選ぶと、機種ごとの具体的な設定手順が確認できます。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 22.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "※ 外部サイトです。TickAt開発元とは関係ありません。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

// ─── 機能カード ───

@Composable
private fun FeatureCard(feature: FeatureInfo, index: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // ミニイラスト
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(IllustSurface),
                contentAlignment = Alignment.Center
            ) {
                when (index) {
                    0 -> WidgetIllustration()
                    1 -> NotificationIllustration()
                    2 -> TaskTypeIllustration()
                }
            }

            Spacer(Modifier.height(12.dp))

            // タイトル
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Canvas(modifier = Modifier.size(8.dp)) {
                    drawCircle(color = feature.color)
                }
                Text(
                    text = feature.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.height(6.dp))

            // 説明
            Text(
                text = feature.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 22.sp
            )
        }
    }
}

// ─── 各機能のミニイラスト ───

@Composable
private fun WidgetIllustration() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "14:32",
            color = IllustPrimaryText,
            fontSize = 28.sp,
            fontWeight = FontWeight.Light
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "ミーティングまで",
                color = IllustSecondText,
                fontSize = 11.sp
            )
            Text(
                text = "あと 28分",
                color = IllustPrimaryText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun NotificationIllustration() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF3A383F),
        modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(0.8f)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "朝のルーティン 終了", color = IllustPrimaryText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text(text = "9:00", color = IllustSecondText, fontSize = 11.sp)
            }
            Text(
                text = "7:00〜9:00",
                color = IllustSecondText,
                fontSize = 12.sp
            )
            Text(
                text = "💬 ストレッチと朝食",
                color = IllustSecondText,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun TaskTypeIllustration() {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.size(16.dp).background(Feature3Color, RoundedCornerShape(4.dp)), contentAlignment = Alignment.Center) {
                Text("▶", color = IllustSurface, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
            Text("タイムブロック", color = IllustPrimaryText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text("9:00〜10:00", color = IllustSecondText, fontSize = 11.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.size(16.dp).background(Feature2Color, RoundedCornerShape(4.dp)), contentAlignment = Alignment.Center) {
                Text("🔔", fontSize = 9.sp)
            }
            Text("リマインダー", color = IllustPrimaryText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text("12:00", color = IllustSecondText, fontSize = 11.sp)
        }
    }
}

// ─── カスタマイズガイドカード ───

@Composable
private fun GuideCard(
    guide: GuideItem,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = guide.emoji,
                        fontSize = 20.sp
                    )
                    Text(
                        text = guide.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = if (isExpanded) "▲" else "▼",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(animationSpec = tween(250)) +
                        fadeIn(animationSpec = tween(250)),
                exit  = shrinkVertically(animationSpec = tween(200)) +
                        fadeOut(animationSpec = tween(150))
            ) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    guide.steps.forEachIndexed { index, step ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                        RoundedCornerShape(6.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 22.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─── FAQアコーディオン ───

@Composable
private fun FaqSection(
    title: String,
    body: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    actionLabel: String? = null,
    onAction: () -> Unit = {}
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (isExpanded) "▲" else "▼",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(animationSpec = tween(250)) +
                    fadeIn(animationSpec = tween(250)),
            exit  = shrinkVertically(animationSpec = tween(200)) +
                    fadeOut(animationSpec = tween(150))
        ) {
            Column(modifier = Modifier.padding(bottom = 16.dp)) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 24.sp
                )
                if (actionLabel != null) {
                    Spacer(Modifier.height(12.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onAction),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        )
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    }
}