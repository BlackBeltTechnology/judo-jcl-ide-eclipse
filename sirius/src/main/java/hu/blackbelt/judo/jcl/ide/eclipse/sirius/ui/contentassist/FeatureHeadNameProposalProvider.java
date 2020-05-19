package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.FeatureProposalCollector;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclFeature;
import hu.blackbelt.judo.meta.jql.jqldsl.NavigationExpression;
import hu.blackbelt.judo.meta.script.builder.jcl.PartialScript;

public class FeatureHeadNameProposalProvider extends AbstractProposalProvider<ScriptProposalProviderContext> {

	public FeatureHeadNameProposalProvider(EObject model, ScriptProposalProviderContext context) {
		super(model, context);
	}

	@Override
	public List<Proposal> getProposals() {
		List<Proposal> result = new ArrayList<>();
		NavigationExpression navigationExpression;
		if (xtextModel instanceof JclFeature) {
			navigationExpression = (NavigationExpression) xtextModel.eContainer();
		} else if (xtextModel instanceof NavigationExpression) {
			navigationExpression = (NavigationExpression) xtextModel;
		} else {
			navigationExpression = null;
		}
		if (navigationExpression != null) {
			PartialScript<Operation> partialScript = context.createScript(navigationExpression.eContainer());
			// the last feature of the expression might be invalid, so we are not using
			// that.
			// it should be valid as well (like this.b when this has both b and b2), but we
			// ignore that
			// as both completions are valid anyway
			NavigationExpression copy = (NavigationExpression) EcoreUtil.copy(navigationExpression);
			if (copy.getFeatures().size() > 0) {
				copy.getFeatures().remove(copy.getFeatures().get(copy.getFeatures().size() - 1));
			}

			Expression expression = context.createExpression(copy, partialScript.getContext());
			result.addAll(new FeatureProposalCollector().getProposals(context, expression));
			result.addAll(new OperationProposalCollector().getProposals(context, expression));
		}
		return result;
	}

}
