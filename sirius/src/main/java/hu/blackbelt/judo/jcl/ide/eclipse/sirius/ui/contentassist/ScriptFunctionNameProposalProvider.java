package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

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

import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.ExpressionProposalProviderContext;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.FunctionProposalCollector;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionCall;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlFunction;
import hu.blackbelt.judo.meta.script.builder.jcl.PartialScript;

public class ScriptFunctionNameProposalProvider extends AbstractProposalProvider<ScriptProposalProviderContext>{

    public ScriptFunctionNameProposalProvider(EObject model, ScriptProposalProviderContext context) {
        super(model, context);
    }

    @Override
    public List<Proposal> getProposals() {
        List<Proposal> proposals = new ArrayList<>();
        if (xtextModel instanceof FunctionCall) {
            FunctionCall functionCall = (FunctionCall) xtextModel;
            addProposals(proposals, functionCall);
        } else if (xtextModel instanceof JqlFunction) {
            addProposals(proposals, (FunctionCall) xtextModel.eContainer());
        }
        return proposals;

    }

    private void addProposals(List<Proposal> proposals, FunctionCall functionCall) {
        PartialScript<Operation> partialScript = context.createScript(functionCall);
        List<Proposal> functionProposals = new ScriptFunctionProposalCollector(partialScript.getScopedContext(), context).getProposals(functionCall);
        proposals.addAll(functionProposals);
    }

}
