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
import java.util.stream.Collectors;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.ObjectExpression;
import hu.blackbelt.judo.meta.expression.collection.ImmutableCollection;

public class OperationProposalCollector {

    public List<Proposal> getProposals(ScriptProposalProviderContext proposalProvider, Expression expression) {
        List<Proposal> result = new ArrayList<>();
        if (expression instanceof ObjectExpression) {
            ObjectExpression objectExpression = (ObjectExpression) expression;
            TransferObjectType objectType = (TransferObjectType) objectExpression
                    .getObjectType(proposalProvider.getExpressionModelAdapter());
            result.addAll(getOperationNameCompletion(objectType));

        } else if (expression instanceof ImmutableCollection) {
            TransferObjectType objectType = (TransferObjectType) ((ImmutableCollection)expression).getObjectType(proposalProvider.getExpressionModelAdapter());
            result.addAll(getOperationNameCompletion(objectType));
        }
        return result;
    }

    private List<Proposal> getOperationNameCompletion(TransferObjectType objectType) {
        return objectType.eContents().stream()
                .filter(elem -> elem instanceof Operation)
                .map(elem -> (Operation) elem)
                .map(elem -> new Proposal.Builder()
                        .withText(elem.getName()+"()")
                        .withDisplayText(elem.getName() + "(" + (elem.getInput() != null ? elem.getInput().getName() : "") + ")")
                        .withImage("action.png")
                        .build())
                .collect(Collectors.toList());
    }

}
