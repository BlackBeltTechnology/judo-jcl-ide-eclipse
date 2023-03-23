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
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.xtext.validation.Check;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.validation.JqlExpressionBuildingValidator;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclAction;
import hu.blackbelt.judo.meta.jcl.validation.JclDslValidator;

public class SiriusJclDslValidator extends JclDslValidator {

    private Map<Resource, JclScriptBuildingValidator> validators = new ConcurrentHashMap<>();

    public SiriusJclDslValidator() {
    }

    @Check
    public void collectScriptBuildingErrors(JclAction call) {
        if (call.eContainer() == null) {
            EObject currentOperation = ResourceHelper.getCurrentProperty(call.eResource().getResourceSet());
            if (!validators.containsKey(call.eResource())) {
                validators.put(call.eResource(), new JclScriptBuildingValidator());
            }
            JclScriptBuildingValidator jclScriptBuildingValidator = validators.get(call.eResource());
            List<JclScriptBuildingValidationError> errors = jclScriptBuildingValidator.collectScriptBuildingErrors(call,
                    currentOperation, false);
            for (JclScriptBuildingValidationError error : errors) {
                if (error.getSource() != null) {
                    error(error.getDescription(), error.getSource(), null);
                } else {
                    error(error.getDescription(), null);
                }
            }

        }
    }

    public void refreshModel() {
        validators.clear();
    }

}
