package demo.e2e

import com.microsoft.playwright.Locator
import com.microsoft.playwright.Page
import com.microsoft.playwright.junit.UsePlaywright
import com.microsoft.playwright.options.WaitUntilState
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junitpioneer.jupiter.RetryingTest

/**
 * Smoke checks for the demo page: the shell comes from the kit, the dashboard is the official
 * GridStack basic demo (`demo/web1.html`) with 11 items and no inner scrollbars, and the language
 * switch relabels the page without rebuilding the layout.
 *
 * The shell lives in a shadow root; Playwright's CSS pierces shadow boundaries, `document.querySelector`
 * does not — so the waits use locators instead of `waitForFunction`.
 */
@UsePlaywright(DemoOptions::class)
class DemoPageTest {
    @RetryingTest(maxAttempts = 2)
    fun `page renders the shell, the logo and an overview`(page: Page) {
        openPage(page)

        assertTrue(page.title().contains("ktjs-gridstack"), "title: ${page.title()}")
        assertTrue(page.locator("img.layout__logo").isVisible(), "the shell shows the project logo")
        assertEquals("Overview", page.locator("gridstack-overview-page h1").textContent())
        assertTrue(
            page.locator("vaadin-side-nav-item[data-route='dashboard']").isVisible(),
            "the sidebar lists the dashboard route",
        )
    }

    @RetryingTest(maxAttempts = 2)
    fun `the dashboard renders the official basic demo with eleven items`(page: Page) {
        openPage(page)
        goToDashboard(page)
        waitForGrid(page)

        val items = page.locator(".grid-stack .grid-stack-item")
        assertEquals(11, items.count(), "the eleven items from demo/web1.html")
        val contents = items.locator(".grid-stack-item-content")
        assertEquals("1", contents.nth(0).textContent())
        assertEquals("2", contents.nth(1).textContent())
        assertTrue((contents.nth(2).textContent() ?: "").contains("Drag me!"), "item 3 has the drag hint")
        assertEquals(1, contents.nth(2).locator("svg").count(), "the hand icon is inlined, no CDN")
        assertEquals("11", contents.nth(10).textContent())

        // The upstream geometry, written by GridStack onto gs-x/gs-y/gs-w/gs-h.
        assertEquals("0", items.nth(0).getAttribute("gs-x"))
        assertEquals("4", items.nth(0).getAttribute("gs-w"))
        assertEquals("0", items.nth(1).getAttribute("gs-y"))
        assertEquals("4", items.nth(1).getAttribute("gs-h"))
        assertEquals("8", items.nth(2).getAttribute("gs-x"))
        assertEquals("2", items.nth(2).getAttribute("gs-w"))
    }

    @RetryingTest(maxAttempts = 2)
    fun `no item has an inner scrollbar`(page: Page) {
        openPage(page)
        goToDashboard(page)
        waitForGrid(page)

        val scrollbars = page.locator(".grid-stack-item-content").evaluateAll(
            "els => els.filter(el => el.scrollHeight > el.clientHeight + 1 || el.scrollWidth > el.clientWidth + 1).length",
        ) as Int
        assertEquals(0, scrollbars, "no card overflows into a scrollbar")
        val overflow = page.locator(".grid-stack-item-content").first().evaluate(
            "el => getComputedStyle(el).overflowY",
        )
        assertEquals("hidden", overflow, "upstream's overflow-y: auto is overridden")
    }

    @RetryingTest(maxAttempts = 2)
    fun `the language switch relabels the page and keeps the items`(page: Page) {
        openPage(page)
        goToDashboard(page)
        waitForGrid(page)

        page.locator("[data-menu='lang']").first().click()
        page.locator("[data-action='lang:zh-Hans']").click()

        assertEquals("zh-Hans", page.locator("html").getAttribute("lang"))
        assertEquals("基础示例", page.locator("gridstack-dashboard-page h1").textContent())
        assertEquals(11, page.locator(".grid-stack .grid-stack-item").count(), "the items survive the switch")
    }

    @RetryingTest(maxAttempts = 2)
    fun `page logs no console errors or failed requests`(page: Page) {
        val consoleErrors = mutableListOf<String>()
        val failedRequests = mutableListOf<String>()
        page.onConsoleMessage { message -> if (message.type() == "error") consoleErrors += message.text() }
        page.onRequestFailed { request -> failedRequests += "${request.url()} ${request.failure()}" }

        openPage(page)
        goToDashboard(page)
        waitForGrid(page)

        assertTrue(consoleErrors.isEmpty(), "console errors: $consoleErrors")
        assertTrue(failedRequests.isEmpty(), "failed requests: $failedRequests")
    }

    private fun goToDashboard(page: Page) {
        page.locator("vaadin-side-nav-item[data-route='dashboard']").click()
        page.waitForSelector("[data-grid]", Page.WaitForSelectorOptions().setTimeout(20_000.0))
    }

    private fun openPage(page: Page) {
        page.navigate("/", Page.NavigateOptions().setWaitUntil(WaitUntilState.NETWORKIDLE))
    }

    /** GridStack creates the items on the first frame; wait until all eleven are present. */
    private fun waitForGrid(page: Page) {
        page.locator(".grid-stack .grid-stack-item").nth(10)
            .waitFor(Locator.WaitForOptions().setTimeout(20_000.0))
    }
}
