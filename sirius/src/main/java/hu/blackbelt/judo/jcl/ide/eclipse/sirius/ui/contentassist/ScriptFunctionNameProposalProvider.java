package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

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
