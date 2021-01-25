package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.model.ScriptBuilderProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.ExpressionProposalProviderContext;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclAction;
import hu.blackbelt.judo.meta.jcl.jcldsl.Statement;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.NavigationExpression;
import hu.blackbelt.judo.meta.script.adapters.ScriptModelAdapter;
import hu.blackbelt.judo.meta.script.builder.jcl.PartialScript;

public class ScriptProposalProviderContext extends ExpressionProposalProviderContext {

	private final Operation currentOperation;
	private final ScriptBuilderProvider scriptBuilderProvider;

	public ScriptProposalProviderContext(ContentAssistContext contentAssistContext) {
		super(contentAssistContext, ScriptBuilderProvider.class);
		currentOperation = (Operation) getCurrentProperty();
		scriptBuilderProvider = (ScriptBuilderProvider) expressionBuilderProvider;
	}

	public Operation getCurrentOperation() {
		return currentOperation;
	}
	
	@Override
	public EsmModelAdapter getExpressionModelAdapter() {
		return scriptBuilderProvider.getModelAdapter();
	}
	
	protected ScriptModelAdapter getScriptModelAdapter() {
		return scriptBuilderProvider.getScriptBuilder().getScriptModelAdapter();
	}
	
	public PartialScript<Operation> createScript(EObject model) {
		EObject part = model;
		while (!(part instanceof JclAction) && !(part instanceof Statement) && part != null) {
			part = part.eContainer();
		}		
		PartialScript partialScript = scriptBuilderProvider.getScriptBuilder().createPartialScript(part, scriptBuilderProvider.getTypeName((NamespaceElement) currentOperation.eContainer()), 
				currentOperation.getName());
		return partialScript;
	}
	
	public PartialScript<Operation> createScript(String jclString) {
		return scriptBuilderProvider.getScriptBuilder().createPartialScript(jclString, scriptBuilderProvider.getTypeName((NamespaceElement) currentOperation.eContainer()), 
				currentOperation.getName());
	}

	public Expression createExpression(JqlExpression jqlExpression, PartialScript<Operation> partialScript) {
		addLambdaVariablesToScope(jqlExpression, partialScript.getScopedContext());
		Expression result = super.createExpression(jqlExpression, partialScript.getScopedContext());
		popLambdaVariablesFromScope(partialScript.getScopedContext());
		return result;
	}

}
