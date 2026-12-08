package com.github.jinahya.kftc.financial.institution.info;

/*-
 * #%L
 * kftc-financial-institution-info
 * %%
 * Copyright (C) 2024 Jinahya, Inc.
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */

import htmlflow.HtmlFlow;
import htmlflow.HtmlPage;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.xmlet.htmlapifaster.Body;
import org.xmlet.htmlapifaster.Element;
import org.xmlet.htmlapifaster.Html;
import org.xmlet.htmlapifaster.Tr;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Objects;

/**
 * Shared helpers for generating self-contained, filterable HTML tables.
 * <p>
 * A generated page has a single {@code <table class="filterable">} whose header cells may hold filter controls:
 * <ul>
 *   <li>{@link #selectFilterHeader(Tr, String, Collection) select} — exact match;</li>
 *   <li>{@link #textFilterHeader(Tr, String) text} — case-insensitive substring match;</li>
 *   <li>{@link #checkboxFilterHeader(Tr, String, Collection) checkboxes} — a row is shown when the checkbox for its
 *   value is checked.</li>
 * </ul>
 * Filters match against the text of the cell in the same column. The first column is a row number which is
 * renumbered for visible rows, and its header shows the {@code visible / total} count.
 */
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@Slf4j
abstract class _KftcFinancialInstitution_HtmlTest {

    /**
     * A label for an empty cell value used by checkbox filters.
     */
    static final String EMPTY_LABEL = "(none)";

    // -----------------------------------------------------------------------------------------------------------------
    /**
     * The classpath resource of the vendored Bootstrap stylesheet, inlined into each page.
     */
    static final String BOOTSTRAP_CSS_RESOURCE = "/html/bootstrap-5.3.3.min.css";

    /**
     * Classes for the generated {@code <table>}; {@code filterable} is the hook for {@link #SCRIPT}.
     */
    static final String TABLE_CLASS = "filterable table table-sm table-bordered table-hover align-middle text-nowrap";

    /**
     * A few additions on top of Bootstrap.
     * <p>
     * Bootstrap's {@code .table-striped} uses {@code :nth-of-type}, which miscounts while rows are hidden, so
     * {@link #SCRIPT} marks visible odd rows with {@code .odd} and they get Bootstrap's own striped colors here.
     */
    static final String STYLE = """
            table.filterable > tbody > tr.odd > * {
                --bs-table-color-type: var(--bs-table-striped-color);
                --bs-table-bg-type: var(--bs-table-striped-bg);
            }
            table.filterable > thead > tr > th { position: sticky; top: 0; z-index: 2; vertical-align: top; }
            table.filterable > thead .form-control, table.filterable > thead .form-select { min-width: 6em; }
            table.filterable td:first-child, table.filterable th:first-child { text-align: end; }
            """;

    /**
     * Follows the OS light/dark preference using Bootstrap's {@code data-bs-theme} attribute.
     */
    static final String THEME_SCRIPT = """
            (function () {
                var mq = window.matchMedia('(prefers-color-scheme: dark)');
                function set() {
                    document.documentElement.setAttribute('data-bs-theme', mq.matches ? 'dark' : 'light');
                }
                set();
                mq.addEventListener('change', set);
            })();
            """;

    private static volatile String bootstrapCss;

    /**
     * Returns the vendored Bootstrap stylesheet, without its source-map comment.
     */
    static String bootstrapCss() {
        var css = bootstrapCss;
        if (css == null) {
            try (var stream = _KftcFinancialInstitution_HtmlTest.class.getResourceAsStream(BOOTSTRAP_CSS_RESOURCE)) {
                Objects.requireNonNull(stream, "no resource for " + BOOTSTRAP_CSS_RESOURCE);
                css = new String(stream.readAllBytes(), StandardCharsets.UTF_8)
                        .replaceAll("/\\*# sourceMappingURL=[^*]*\\*/\\s*$", "");
            } catch (final IOException ioe) {
                throw new UncheckedIOException(ioe);
            }
            bootstrapCss = css;
        }
        return css;
    }

    static final String SCRIPT = """
            (function () {
                var table = document.querySelector('table.filterable');
                var countEl = table.querySelector('thead .count');
                var rows = Array.prototype.map.call(table.tBodies[0].rows, function (tr) {
                    return {
                        tr: tr,
                        num: tr.cells[0],
                        texts: Array.prototype.map.call(tr.cells, function (td) {
                            return td.textContent.trim();
                        })
                    };
                });
                rows.forEach(function (r) {
                    r.lower = r.texts.map(function (t) { return t.toLowerCase(); });
                });
                var controls = Array.prototype.slice.call(table.querySelectorAll('thead .filter'));
                controls.forEach(function (c) { c._col = c.closest('th').cellIndex; });
                function predicates() {
                    var list = [];
                    var unchecked = {};
                    controls.forEach(function (c) {
                        if (c.type === 'checkbox') {
                            if (!c.checked) {
                                (unchecked[c._col] = unchecked[c._col] || {})[c.value] = true;
                            }
                        } else if (c.tagName === 'SELECT') {
                            if (c.value !== '') {
                                list.push(function (r) { return r.texts[c._col] === c.value; });
                            }
                        } else {
                            var typed = c.value.trim().toLowerCase();
                            if (typed !== '') {
                                list.push(function (r) { return r.lower[c._col].indexOf(typed) !== -1; });
                            }
                        }
                    });
                    Object.keys(unchecked).forEach(function (col) {
                        var set = unchecked[col];
                        list.push(function (r) { return !set[r.texts[col]]; });
                    });
                    return list;
                }
                function apply() {
                    var list = predicates();
                    var n = 0;
                    rows.forEach(function (r) {
                        var visible = list.every(function (p) { return p(r); });
                        r.tr.hidden = !visible;
                        if (visible) {
                            n++;
                            r.num.textContent = n;
                            r.tr.className = n % 2 ? 'odd' : '';
                        }
                    });
                    countEl.textContent = n + ' / ' + rows.length;
                }
                var timer;
                controls.forEach(function (c) {
                    if (c.type === 'search') {
                        c.addEventListener('input', function () {
                            clearTimeout(timer);
                            timer = setTimeout(apply, 150);
                        });
                    }
                    c.addEventListener('change', apply);
                });
                apply();
            })();
            """;

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Writes the document head (charset, title, viewport, theme script, inlined Bootstrap and extra style) and returns the opened {@code <body>}.
     *
     * @param indented {@code false} to write compact output (recommended for large tables).
     */
    static Body<Html<HtmlPage>> body(final Appendable out, final String title, final boolean indented) {
        return HtmlFlow.doc(out)
                .setIndented(indented)
                .html()
                .attrLang("ko")
                .head()
                .meta().attrCharset("UTF-8").__()
                .title().text(title).__()
                .meta().attrName("viewport").attrContent("width=device-width, initial-scale=1").__()
                .script().raw(THEME_SCRIPT).__()
                .style().raw(bootstrapCss()).__()
                .style().raw(STYLE).__()
                .__() // </head>
                .body().attrClass("container-fluid py-3");
    }

    /**
     * Adds the {@code #} header cell, which also shows the {@code visible / total} count.
     */
    static <Z extends Element> void numberHeader(final Tr<Z> tr) {
        tr.th()
                .text("#")
                .br().__()
                .span().attrClass("count badge text-bg-secondary fw-normal").__()
                .__(); // </th>
    }

    /**
     * Adds a {@code <th>} holding a {@code <select>}; a row is shown when its cell equals the selected value.
     */
    static <Z extends Element> void selectFilterHeader(final Tr<Z> tr, final String label,
                                                       final Collection<String> values) {
        final var select = tr.th()
                .text(label)
                .select().attrClass("filter form-select form-select-sm mt-1").addAttr("aria-label", label)
                .option().attrValue("").text("(All)").__();
        values.forEach(v -> select.option().attrValue(v).text(v).__());
        select.__() // </select>
                .__(); // </th>
    }

    /**
     * Adds a {@code <th>} holding a search {@code <input>}; a row is shown when its cell contains the typed text
     * (case-insensitive).
     */
    static <Z extends Element> void textFilterHeader(final Tr<Z> tr, final String label) {
        tr.th()
                .text(label)
                .input().addAttr("type", "search").attrClass("filter form-control form-control-sm mt-1")
                .addAttr("placeholder", "Search").addAttr("aria-label", label)
                .__() // </input>
                .__(); // </th>
    }

    /**
     * Adds a {@code <th>} holding one checkbox per value (all checked by default); a row is shown when the checkbox
     * for its cell value is checked. An empty value is labelled {@value #EMPTY_LABEL}.
     */
    static <Z extends Element> void checkboxFilterHeader(final Tr<Z> tr, final String label,
                                                         final Collection<String> values) {
        final var th = tr.th().text(label);
        values.forEach(v -> th.div().attrClass("form-check fw-normal")
                .label().attrClass("form-check-label")
                .input().addAttr("type", "checkbox").attrClass("filter form-check-input").attrValue(v)
                .addAttr("checked", "checked")
                .__() // </input>
                .text(v.isEmpty() ? EMPTY_LABEL : v)
                .__() // </label>
                .__() // </div>
        );
        th.__(); // </th>
    }

    /**
     * Returns specified value, or an empty string when it is {@code null}.
     */
    static String cell(final Object value) {
        return value == null ? "" : value.toString();
    }
}
