package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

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
