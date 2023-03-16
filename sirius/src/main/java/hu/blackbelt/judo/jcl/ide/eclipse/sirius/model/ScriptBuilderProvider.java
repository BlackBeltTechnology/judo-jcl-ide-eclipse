package hu.blackbelt.judo.jcl.ide.eclipse.sirius.model;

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

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ExpressionBuilderProvider;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.expression.TypeName;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuilder;
import hu.blackbelt.judo.meta.expression.support.ExpressionModelResourceSupport;
import hu.blackbelt.judo.meta.script.adapters.esm.EsmScriptExpressionModelAdapter;
import hu.blackbelt.judo.meta.script.adapters.esm.EsmScriptModelAdapter;
import hu.blackbelt.judo.meta.script.builder.jcl.JclScriptBuilder;

public class ScriptBuilderProvider extends ExpressionBuilderProvider {

    private JclScriptBuilder scriptBuilder;

    public ScriptBuilderProvider(EObject currentTransferObject, boolean resolveDerived) {
        super(currentTransferObject, e -> new EsmScriptExpressionModelAdapter(e, e), resolveDerived);
        scriptBuilder = new JclScriptBuilder(expressionBuilder, new EsmScriptModelAdapter(modelAdapter));
    }

    public JclScriptBuilder getScriptBuilder() {
        return scriptBuilder;
    }

}
