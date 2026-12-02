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

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.Objects;

@Slf4j
class KftcFinancialInstitution_BranchInfoSet_HtmlTest extends _KftcFinancialInstitution_HtmlTest {

    // -----------------------------------------------------------------------------------------------------------------
    @Test
    void __() throws IOException {
        final var instance = KftcFinancialInstitutionBranchInfoSet.getInstance1();
        final var path = _IoTestUtils.buildOutputFile("branch_info_set.html");
        try (var stream = new FileOutputStream(path.toFile());
             var writer = new OutputStreamWriter(stream, StandardCharsets.UTF_8)) {
            final var list = instance.list().stream()
                    .sorted(Comparator.comparing(KftcFinancialInstitutionBranchInfo::getBranchCode))
                    .toList();

            final var body = body(writer, "KFTC Financial Institution Branch Info", false);
            final var headerRow = body
                    .table().attrClass(TABLE_CLASS)
                    .thead()
                    .tr();
            numberHeader(headerRow);
            textFilterHeader(headerRow, "Branch Code");
            textFilterHeader(headerRow, "Institution");
            textFilterHeader(headerRow, "Branch Name");
            textFilterHeader(headerRow, "Phone");
            textFilterHeader(headerRow, "Fax");
            textFilterHeader(headerRow, "Postal Code");
            textFilterHeader(headerRow, "Address");
            checkboxFilterHeader(headerRow, "Status",
                                 list.stream().map(e -> cell(e.getStatus())).distinct().sorted().toList());
            textFilterHeader(headerRow, "Managing Branch");
            final var tbody = headerRow
                    .__() // </tr>
                    .__() // </thead>
                    .tbody();

            for (int i = 0; i < list.size(); i++) {
                final var e = list.get(i);
                Objects.requireNonNull(e, "null element at " + i);
                tbody.tr()
                        .td().text(Integer.toString(i + 1)).__()
                        .td().text(cell(e.getBranchCode())).__()
                        .td().text(cell(e.getFinancialInstitutionName())).__()
                        .td().text(cell(e.getBranchName())).__()
                        .td().text(cell(e.getPhoneNumber())).__()
                        .td().text(cell(e.getFaxNumber())).__()
                        .td().text(cell(e.getPostalCode())).__()
                        .td().text(cell(e.getAddress())).__()
                        .td().text(cell(e.getStatus())).__()
                        .td().text(cell(e.getManagingBranchCode())).__()
                        .__(); // </tr>
            }

            tbody.__() // </tbody>
                    .__() // </table>
                    .script().raw(SCRIPT).__()
                    .__() // </body>
                    .__(); // </html>
        }
    }
}
