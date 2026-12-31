package com.tao0524.tickat.ui.component

import androidx.activity.ComponentActivity
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import com.google.android.play.core.review.ReviewManagerFactory
import com.tao0524.tickat.ui.screen.settings.displaySettingsDataStore
import com.tao0524.tickat.ui.screen.tasklist.KEY_GUIDE_STEP
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// 前にレビューのカードを頼んだ時刻（ミリ秒）。まだ頼んでいなければ値なし
private val KEY_LAST_REVIEW_REQUEST = longPreferencesKey("last_review_request")

private const val DAY_MILLIS = 24L * 60 * 60 * 1000
private const val MIN_INSTALLED_MILLIS = 7 * DAY_MILLIS
private const val REVIEW_INTERVAL_MILLIS = 90 * DAY_MILLIS

// 予定を保存して一覧に戻ったときに呼ぶ。次の3つがそろったときだけ、Google Play にレビューのカードを頼む。
// ・TickAt を入れてから7日以上たっている（更新では、入れた日は変わらない）
// ・「TickAtへようこそ！」の説明の途中でない（最初の案内は、終わらないと予定を保存できない）
// ・前に頼んでから90日以上たっている
// カードを出すかどうかは Google Play が決める。出たか、レビューが書かれたかは、アプリからは分からない（公式資料）。
// 失敗しても利用者には知らせず、ふだんの動きを変えない（公式資料）
internal suspend fun requestReviewIfEligible(activity: ComponentActivity, isListShown: () -> Boolean) {
    val now = System.currentTimeMillis()
    val installedAt = activity.packageManager.getPackageInfo(activity.packageName, 0).firstInstallTime
    if (now - installedAt < MIN_INSTALLED_MILLIS) return

    val prefs = activity.displaySettingsDataStore.data.first()
    if ((prefs[KEY_GUIDE_STEP] ?: 0) in 1..3) return
    if (now - (prefs[KEY_LAST_REVIEW_REQUEST] ?: 0L) < REVIEW_INTERVAL_MILLIS) return

    val manager = ReviewManagerFactory.create(activity)
    manager.requestReviewFlow().addOnCompleteListener { task ->
        // 返事を待つ間に、別の画面を開いたりアプリを離れたりしていたら出さない
        val canShow = isListShown() && activity.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        if (task.isSuccessful && canShow) {
            activity.lifecycleScope.launch {
                activity.displaySettingsDataStore.edit { it[KEY_LAST_REVIEW_REQUEST] = now }
            }
            manager.launchReviewFlow(activity, task.result)
        }
    }
}
