package demo.page.dashboard

import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class DashboardTexts(
    override val i18nLang: Lang,
    val title: String,
    val summary: String,
    val gridHeading: String,
    val hint: String,
) : Localized
