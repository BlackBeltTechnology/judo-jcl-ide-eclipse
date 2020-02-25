package hu.blackbelt.judo.jcl.ide.eclipse.sirius.model;

import java.util.Optional;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;

import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.expression.TypeName;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuilder;
import hu.blackbelt.judo.meta.expression.support.ExpressionModelResourceSupport;
import hu.blackbelt.judo.meta.script.adapters.esm.EsmScriptExpressionModelAdapter;
import hu.blackbelt.judo.meta.script.adapters.esm.EsmScriptModelAdapter;
import hu.blackbelt.judo.meta.script.builder.jcl.JclScriptBuilder;

public class ScriptBuilderProvider {

	private JclScriptBuilder scriptBuilder;
	private EsmModelAdapter modelAdapter;
	private TypeName typeName;

	public ScriptBuilderProvider(EObject currentElem) {
		if (modelAdapter == null) {
			ResourceSet esmResourceSet = currentElem.eResource().getResourceSet();
			ExpressionModelResourceSupport expressionModelResourceSupport = ExpressionModelResourceSupport
					.expressionModelResourceSupportBuilder().uri(URI.createURI("urn:sirius.judo-meta-expression"))
					.build();
			modelAdapter = new EsmScriptExpressionModelAdapter(esmResourceSet, esmResourceSet);
			typeName = modelAdapter.getTypeName((NamespaceElement) currentElem).get();
			JqlExpressionBuilder expressionBuilder = new JqlExpressionBuilder<>(modelAdapter,
					expressionModelResourceSupport.getResource());
			scriptBuilder = new JclScriptBuilder(expressionBuilder, new EsmScriptModelAdapter(modelAdapter));
		}

	}
	
	public JclScriptBuilder getScriptBuilder() {
		return scriptBuilder;
	}

	public TypeName getTypeName() {
		return typeName;
	}
	
	public EsmModelAdapter getModelAdapter() {
		return modelAdapter;
	}
	
}
