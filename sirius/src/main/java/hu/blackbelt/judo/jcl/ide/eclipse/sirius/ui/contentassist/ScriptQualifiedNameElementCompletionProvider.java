package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.NamespaceElementProposalCollector;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.QualifiedNameElementProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingContext;
import hu.blackbelt.judo.meta.jcl.jcldsl.CreateStatement;
import hu.blackbelt.judo.meta.jcl.jcldsl.Declaration;
import hu.blackbelt.judo.meta.jcl.jcldsl.impl.CreateStatementImpl;
import hu.blackbelt.judo.meta.jql.jqldsl.NavigationExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.QualifiedName;

public class ScriptQualifiedNameElementCompletionProvider extends AbstractProposalProvider<ScriptProposalProviderContext> {

	private QualifiedNameElementProposalProvider qualifiedNameElementProposalProvider;

	public ScriptQualifiedNameElementCompletionProvider(EObject model, ScriptProposalProviderContext context) {
		super(model, context);
		
	}
	
	@Override
	public List<Proposal> getProposals() {
		List<Proposal> result = new ArrayList<>();
		if (xtextModel instanceof QualifiedName) {
			// we are completing a qualified name segment
			QualifiedName qName = (QualifiedName) xtextModel;
			if (qName.eContainer() instanceof Declaration) {
				createDeclarationQNamePartCompletion(result, (Declaration) qName.eContainer());
			} else {
				result.addAll(new NamespaceElementProposalCollector(Arrays.asList(Package.class, TransferObjectType.class)).getProposals(context, qName));
			}
		} else if (xtextModel instanceof Declaration) {
			Declaration declaration = (Declaration) xtextModel;
			createDeclarationQNamePartCompletion(result, declaration);
		} else if (xtextModel instanceof CreateStatement) {
			CreateStatement createStatement = (CreateStatement) xtextModel;
			result.addAll(new NamespaceElementProposalCollector(Arrays.asList(Package.class, TransferObjectType.class)).getProposals(context, createStatement.getType()));
		} else {
			// we actually started a qualified name somewhere, where an expression is allowed		
			result.addAll(new LocalVariablesProposalCollector(Proposal.MAX_PRIORITY).getProposals(context, xtextModel));
			result.addAll(new NamespaceElementProposalCollector(Arrays.asList(Package.class, TransferObjectType.class)).getProposals(context, null));			
		}
		return result;
	}

	private void createDeclarationQNamePartCompletion(List<Proposal> result, Declaration declaration) {		
		if (declaration.getName() == null) {
			// left side
			result.addAll(new NamespaceElementProposalCollector().getProposals(context, declaration.getType()));
		} else {
			// right side
			result.addAll(new LocalVariablesProposalCollector(Proposal.MAX_PRIORITY).getProposals(context, xtextModel));
			// only packages and TransferObjectTypes
			result.addAll(new NamespaceElementProposalCollector(Arrays.asList(Package.class, TransferObjectType.class)).getProposals(context, null));
		}
	}

}
