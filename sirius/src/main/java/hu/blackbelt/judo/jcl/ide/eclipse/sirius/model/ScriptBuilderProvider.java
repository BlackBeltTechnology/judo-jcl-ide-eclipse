package hu.blackbelt.judo.jcl.ide.eclipse.sirius.model;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ExpressionBuilderProvider;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.expression.TypeName;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuilder;
import hu.blackbelt.judo.meta.expression.support.ExpressionModelResourceSupport;
import hu.blackbelt.judo.meta.script.adapters.esm.EsmScriptExpressionModelAdapter;
import hu.blackbelt.judo.meta.script.adapters.esm.EsmScriptModelAdapter;
import hu.blackbelt.judo.meta.script.builder.jcl.JclScriptBuilder;

public class ScriptBuilderProvider extends ExpressionBuilderProvider {

	private JclScriptBuilder scriptBuilder;

	public ScriptBuilderProvider(EObject currentTransferObject, boolean resolveDerived) {
		super(currentTransferObject, EsmScriptExpressionModelAdapter.class, resolveDerived);
		if (scriptBuilder == null) {
			scriptBuilder = new JclScriptBuilder(expressionBuilder, new EsmScriptModelAdapter(modelAdapter));
		}

	}
	
	public JclScriptBuilder getScriptBuilder() {
		return scriptBuilder;
	}
	
}
