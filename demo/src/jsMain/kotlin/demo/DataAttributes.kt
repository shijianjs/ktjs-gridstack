package demo

import io.github.shijianjs.ktjs.dom.attribute.Attribute
import io.github.shijianjs.ktjs.dom.attribute.dataBooleanAttribute
import web.html.HTMLElement

/** Marks the element the grid is mounted into; the e2e suite uses it as the route ready signal. */
val HTMLElement.dataGridAttr: Attribute<Boolean>
    get() = dataBooleanAttribute("grid")
