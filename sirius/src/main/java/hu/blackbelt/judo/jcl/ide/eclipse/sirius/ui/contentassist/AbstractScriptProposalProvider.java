package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.model.ScriptBuilderProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractExpressionProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclAction;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;
import hu.blackbelt.judo.meta.script.Script;
import hu.blackbelt.judo.meta.script.adapters.ScriptModelAdapter;
import hu.blackbelt.judo.meta.script.builder.jcl.JclScriptBuildingContext;
import hu.blackbelt.judo.meta.script.builder.jcl.PartialScript;

public abstract class AbstractScriptProposalProvider extends AbstractExpressionProposalProvider {

	protected ScriptBuilderProvider scriptBuilderProvider;
	protected Operation currentOperation; 
	
	public AbstractScriptProposalProvider(EObject model, ContentAssistContext context) {
		super(model, context);
		currentOperation = (Operation) currentProperty;
		scriptBuilderProvider = new ScriptBuilderProvider(currentEntity);
	}
	
	@Override
	public EsmModelAdapter getExpressionModelAdapter() {
		return scriptBuilderProvider.getModelAdapter();
	}
	
	protected ScriptModelAdapter getScriptModelAdapter() {
		return scriptBuilderProvider.getScriptBuilder().getScriptModelAdapter();
	}
	
	public PartialScript<Operation> createScript(EObject model) {
		return scriptBuilderProvider.getScriptBuilder().createPartialScript(model, scriptBuilderProvider.getTypeName(), 
				currentOperation.getName());
	}
	
	public PartialScript<Operation> createScript(String jclString) {
		return scriptBuilderProvider.getScriptBuilder().createPartialScript(jclString, scriptBuilderProvider.getTypeName(), 
				currentOperation.getName());
	}
	
}
