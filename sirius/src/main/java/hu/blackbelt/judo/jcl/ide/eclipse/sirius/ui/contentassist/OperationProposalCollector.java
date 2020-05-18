package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractExpressionProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.ObjectExpression;

public class OperationProposalCollector {

	public List<Proposal> getProposals(AbstractExpressionProposalProvider proposalProvider, Expression expression) {
		List<Proposal> result = new ArrayList<>();
		if (expression instanceof ObjectExpression) {
			ObjectExpression objectExpression = (ObjectExpression) expression;
			EntityType objectType = (EntityType) objectExpression
					.getObjectType(proposalProvider.getExpressionModelAdapter());
			result.addAll(getEntityCompletion(objectType));

		}
		return result;
	}

	private List<Proposal> getEntityCompletion(EntityType objectType) {
		return objectType.eContents().stream()
				.filter(elem -> elem instanceof Operation)
				.map(elem -> (Operation) elem)
				.map(elem -> new Proposal.Builder()
						.withText(elem.getName()+"()")
						.withDisplayText(elem.getName() + "(" + (elem.getInput() != null ? elem.getInput().getName() : "") + ")")
						.build())
				.collect(Collectors.toList());
	}

}
