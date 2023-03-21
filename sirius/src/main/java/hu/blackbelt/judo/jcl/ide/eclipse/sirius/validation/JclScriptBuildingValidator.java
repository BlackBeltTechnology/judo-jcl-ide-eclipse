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

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.model.ScriptBuilderProvider;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclAction;
import hu.blackbelt.judo.meta.script.builder.jcl.JclScriptBuildException;
import hu.blackbelt.judo.meta.script.builder.jcl.JclScriptBuildingError;
import org.eclipse.emf.ecore.EObject;

import java.util.ArrayList;
import java.util.List;

public class JclScriptBuildingValidator {

    private ScriptBuilderProvider scriptBuilderProvider;

    public List<JclScriptBuildingValidationError> collectScriptBuildingErrors(JclAction call, EObject currentOperation,
            boolean resolveDerived) {
        List<JclScriptBuildingValidationError> errors = new ArrayList<>();
        if (scriptBuilderProvider == null) {
            scriptBuilderProvider = new ScriptBuilderProvider(currentOperation.eContainer(), resolveDerived);
        }
        try {
            scriptBuilderProvider.getScriptBuilder().createScript(call, scriptBuilderProvider.getTypeName((NamespaceElement) currentOperation.eContainer()),
                    ((Operation) currentOperation).getName());
        } catch (JclScriptBuildException e) {
            if (!e.getErrors().isEmpty()) {
                for (JclScriptBuildingError error : e.getErrors()) {
                    errors.add(new JclScriptBuildingValidationError(error.getDescription(), error.getJclObject()));
                }
            } else {
                errors.add(new JclScriptBuildingValidationError(e.getMessage(), e.getJclObject()));
            }
        } catch (Exception e) {
            errors.add(new JclScriptBuildingValidationError(e.getMessage() == null ? e.toString() : e.getMessage(), null));
        }
        return errors;
    }

}
