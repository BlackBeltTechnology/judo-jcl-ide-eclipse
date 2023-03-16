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
import java.util.Collection;
import java.util.List;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.expression.variable.Variable;
import hu.blackbelt.judo.meta.jcl.jcldsl.Declaration;
import hu.blackbelt.judo.meta.script.builder.jcl.PartialScript;

public class LocalVariablesProposalCollector {

    private int basePriority;

    public LocalVariablesProposalCollector(int basePriority) {
        this.basePriority = basePriority;
    }

    public List<Proposal> getProposals(ScriptProposalProviderContext context, EObject model) {
        List<Proposal> result = new ArrayList<>();
        PartialScript<Operation> partialScript = null;
        if (model == null) {
            partialScript = context.createScript("");
        } else {
            partialScript = context.createScript(model);
        }
        if (partialScript != null) {
            Collection<Variable> variables = partialScript.getScopedContext().getVariables();
            // add variables except the currently declared one
            for (Variable variable : variables) {
                if (!(model instanceof Declaration && variable.getName().equals(((Declaration)model).getName()))) {
                    result.add(new Proposal.Builder().withText(variable.getName()).withPriority(basePriority).build());
                }
            }
        }
        return result;
    }

}
