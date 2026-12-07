package bg.pu.mobileapps.tasks.util

import android.content.Context
import android.content.Intent
import bg.pu.mobileapps.tasks.R

object ShareHelper {

    fun share(context: Context, text: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(
            sendIntent,
            context.getString(R.string.share_chooser_title)
        )
        context.startActivity(chooser)
    }
}