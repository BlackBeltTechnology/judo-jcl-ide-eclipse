package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.FunctionProposal;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.FunctionProposalCollector;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.script.builder.jcl.JclScriptBuildingContext;

public class ScriptFunctionProposalCollector extends FunctionProposalCollector {

	private ScriptFunctionProposals scriptfunctionProposals = new ScriptFunctionProposals();
	
	public ScriptFunctionProposalCollector(JclScriptBuildingContext<Operation> context) {
		super(context);
	}
	
	@Override
	protected List<FunctionProposal> getFunctions(Expression operandExpression) {
		List<FunctionProposal> result = new ArrayList<>();
		result.addAll(super.getFunctions(operandExpression));
		result.addAll(scriptfunctionProposals.getFunctionsForExpression(operandExpression));
		return result;
	}
	
}
