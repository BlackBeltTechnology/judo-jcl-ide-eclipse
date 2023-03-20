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
import java.util.Optional;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProviderContext;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.FeatureProposalCollector;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclExpression;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclFeature;
import hu.blackbelt.judo.meta.jql.jqldsl.*;
import hu.blackbelt.judo.meta.script.builder.jcl.PartialScript;

public class FeatureHeadNameProposalProvider extends AbstractProposalProvider<ScriptProposalProviderContext> {

    public FeatureHeadNameProposalProvider(EObject model, ScriptProposalProviderContext context) {
        super(model, context);
    }

    @Override
    public List<Proposal> getProposals() {
        List<Proposal> result = new ArrayList<>();
        JqlExpression baseExpression;
        if (xtextModel instanceof JclFeature) {
            baseExpression = (NavigationExpression) xtextModel.eContainer();
        } else if (xtextModel instanceof NavigationExpression) {
            // the last feature of the expression might be invalid, so we are not using
            // that.
            // It could be valid as well (like this.b when this has both b and b2), but we
            // ignore that
            // as both completions are valid anyway
            NavigationExpression navigationExpression = (NavigationExpression) xtextModel;
            NavigationExpression copy;
            Optional<JclExpression> insideFunction = insideFunction(navigationExpression);
            if (insideFunction.isPresent()) {
                copy = AbstractProposalProviderContext.replaceAncestorWithCopy(JclExpression.class, navigationExpression);
                baseExpression =  insideFunction.get().getExpression();
            }
            else {
                copy = (NavigationExpression) EcoreUtil.copy(navigationExpression);
            }
            if (copy.getFeatures().size() > 0) {
                copy.getFeatures().remove(copy.getFeatures().size() - 1);
            }
            baseExpression = copy;
        } else if (xtextModel instanceof FunctionCall) {
            FunctionCall functionCall = (FunctionCall) xtextModel;
            FunctionCall functionCallCopy = AbstractProposalProviderContext.replaceAncestorWithCopy(FunctionedExpression.class, functionCall);
            functionCallCopy.getFeatures().remove(functionCallCopy.getFeatures().size() - 1);
            baseExpression = (JqlExpression) EcoreUtil.getRootContainer(functionCallCopy);
        } else {
            baseExpression = null;
        }
        if (baseExpression != null) {
            PartialScript<Operation> partialScript = context.createScript(xtextModel);
            Expression expression = context.createExpression(baseExpression, partialScript);
            result.addAll(new FeatureProposalCollector().getProposals(context, expression));
            result.addAll(new OperationProposalCollector().getProposals(context, expression));
        }
        return result;
    }

    private Optional<JclExpression> insideFunction(NavigationExpression navigation) {
        boolean result = false;
        EObject current = navigation;
        Optional<JclExpression> containingExpression = Optional.empty();
        while (current.eContainer() != null && result == false) {
            if (current.eContainer() instanceof FunctionCall) {
                result = true;
            }
            current = current.eContainer();
        }
        if (result) {
            while (current.eContainer() != null && !containingExpression.isPresent()) {
                if (current.eContainer() instanceof JclExpression) {
                    containingExpression = Optional.of((JclExpression)current.eContainer());
                }
                current = current.eContainer();
            }
        }
        return containingExpression;
    }

}
