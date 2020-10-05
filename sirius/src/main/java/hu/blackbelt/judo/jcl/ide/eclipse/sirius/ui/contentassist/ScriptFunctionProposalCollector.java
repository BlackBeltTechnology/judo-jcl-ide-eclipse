package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.FunctionProposal;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.FunctionProposalCollector;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.script.TypeReference;
import hu.blackbelt.judo.meta.script.builder.jcl.JclScriptBuildingContext;

public class ScriptFunctionProposalCollector extends FunctionProposalCollector {

	private ScriptFunctionProposals scriptfunctionProposals = new ScriptFunctionProposals();

	private static String[] objectExpressionFunctions = new String[] {
			"CONTAINER", "KINDOF", "ASTYPE", "TYPEOF", "ISDEFINED", "ISUNDEFINED" };

	public ScriptFunctionProposalCollector(JclScriptBuildingContext<Operation> context) {
		super(context);
		for (String objectExpressionFunction : objectExpressionFunctions) {
			expressionFunctionProposals.setFilter(objectExpressionFunction, exp -> !(exp instanceof TypeReference));
		}
	}

	@Override
	protected List<FunctionProposal> getFunctions(Expression operandExpression) {
		List<FunctionProposal> result = new ArrayList<>();
		result.addAll(super.getFunctions(operandExpression));
		result.addAll(scriptfunctionProposals.getFunctionsForExpression(operandExpression));
		return result;
	}

}
