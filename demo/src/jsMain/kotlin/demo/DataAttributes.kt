package demo

import io.github.shijianjs.ktjs.dom.attribute.Attribute
import io.github.shijianjs.ktjs.dom.attribute.dataBooleanAttribute
import io.github.shijianjs.ktjs.dom.attribute.dataIntAttribute
import web.html.HTMLElement

/**
 * The `data-*` hooks this demo writes, each declared once.
 *
 * A `dataset["name"]` call site spells the name again, where a typo compiles and silently
 * selects nothing. Here the name exists once and the call site is a typed assignment.
 */

/** How many cards the dashboard holds. */
val HTMLElement.dataCardsAttr: Attribute<Int>
    get() = dataIntAttribute("cards")

/** How many columns the dashboard shows. */
val HTMLElement.dataColumnsAttr: Attribute<Int>
    get() = dataIntAttribute("columns")

/** Marks the element the grid is mounted into. */
val HTMLElement.dataGridAttr: Attribute<Boolean>
    get() = dataBooleanAttribute("grid")
