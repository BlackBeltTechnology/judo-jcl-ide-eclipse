package hu.blackbelt.judo.jcl.ide.eclipse.sirius.validation;

/*-
 * #%L
 * Judo :: Jcl :: Model :: JCL IDE Sirius Integration
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import java.util.List;
import java.util.stream.Collectors;

import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclAction;
import hu.blackbelt.judo.meta.jcl.runtime.JclParseException;
import hu.blackbelt.judo.meta.jcl.runtime.JclParser;

public class JclEvlValidator {

    private JclScriptBuildingValidator jclScriptBuildingValidator = new JclScriptBuildingValidator();

    public JclEvlValidator() {

    }

    public String isOk(Object param) {
        String errors = null;
        if (param instanceof Operation) {
            Operation operation = (Operation) param;
            String body = operation.getBody();
            JclParser jclParser = new JclParser();
            try {
                JclAction call = jclParser.parseString(body);
                List<JclScriptBuildingValidationError> scriptBuildingErrors = jclScriptBuildingValidator
                        .collectScriptBuildingErrors(call, operation, true);
                if (!scriptBuildingErrors.isEmpty()) {
                    errors = scriptBuildingErrors.stream().map(JclScriptBuildingValidationError::getDescription).collect(Collectors.joining(","));
                }
            } catch (JclParseException e) {
                errors = e.getErrors().stream().map(diagnostic -> String.format("%s at %s:%s", diagnostic.getMessage(),
                        diagnostic.getLine(), diagnostic.getColumn())).collect(Collectors.joining(", "));

            } catch (Exception e) {
                e.printStackTrace(System.out);
                errors = e.getMessage();
            }
        }
        return errors;
    }

}
