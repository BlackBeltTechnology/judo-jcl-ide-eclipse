package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.ExpressionProposalProviderContext;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.FunctionProposal;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.FunctionProposalCollector;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.builder.jql.ExpressionBuildingVariableResolver;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionCall;
import hu.blackbelt.judo.meta.script.TypeReference;
import hu.blackbelt.judo.meta.script.builder.jcl.JclScriptBuilder;
import hu.blackbelt.judo.meta.script.builder.jcl.JclScriptBuildingContext;

public class ScriptFunctionProposalCollector extends FunctionProposalCollector {

	private ScriptFunctionProposals scriptfunctionProposals = new ScriptFunctionProposals();

	/* TypeReferences are also act as a kind of ObjectExpression, but the following are not valid for those. */
	private static String[] objectExpressionFunctions = new String[] {
			"CONTAINER", "ISDEFINED", "ISUNDEFINED" };
	
	public ScriptFunctionProposalCollector(ExpressionBuildingVariableResolver jclScriptBuildingContext, ExpressionProposalProviderContext expressionProposalProviderContext) {
		super(jclScriptBuildingContext, expressionProposalProviderContext); 
		// we need to initialize with the current context as expressions should be able to use script variables
		for (String objectExpressionFunction : objectExpressionFunctions) {
			expressionFunctionProposals.setFilter(objectExpressionFunction, exp -> !(exp instanceof TypeReference));
		}
        for (String unsupportedFunction : JclScriptBuilder.unsupportedFunctions) {
            expressionFunctionProposals.setFilter(unsupportedFunction.toUpperCase(), exp -> false);
        }
        		
	}

	@Override
	protected List<FunctionProposal> getFunctions(Expression operandExpression) {
		List<FunctionProposal> result = new ArrayList<>();
		result.addAll(super.getFunctions(operandExpression));
		result.addAll(scriptfunctionProposals.getFunctionsForExpression(operandExpression));
		return result;
	}
	
	@Override
	public List<Proposal> getProposals(FunctionCall functionCall) {
		return super.getProposals(functionCall);
	}

}
