package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import static hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProviderContext.findParent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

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
			Collection<Variable> variables = partialScript.getContext().getVariables();
			for (Variable variable : variables) {
				// add variables except the currently declared one
					result.add(new Proposal.Builder().withText(variable.getName()).withPriority(basePriority).build());
			}
		}
		return result;
	}
	
}
