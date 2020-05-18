package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.NamespaceElementProposalCollector;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.QualifiedNameElementProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.jcl.jcldsl.CreateStatement;
import hu.blackbelt.judo.meta.jcl.jcldsl.Declaration;
import hu.blackbelt.judo.meta.jcl.jcldsl.impl.CreateStatementImpl;
import hu.blackbelt.judo.meta.jql.jqldsl.NavigationExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.QualifiedName;

public class ScriptQualifiedNameElementCompletionProvider extends AbstractScriptProposalProvider {

	private QualifiedNameElementProposalProvider qualifiedNameElementProposalProvider;


	public ScriptQualifiedNameElementCompletionProvider(EObject model, ContentAssistContext context) {
		super(model, context);
		
	}
	

	@Override
	public List<Proposal> getProposals() {
		List<Proposal> result = new ArrayList<>();
		if (model instanceof QualifiedName) {
			// we are completing a qualified name segment
			QualifiedName qName = (QualifiedName) model;
			result.addAll(new NamespaceElementProposalCollector().getProposals(this, qName));
		} else if (model instanceof Declaration) {
			// we are at the beginning
			result.add(new Proposal.Builder().withText(esmModel.getName()).build());
			result.addAll(new PrimitiveProposalCollector().getProposals(this, model));
		} else if (model instanceof CreateStatement) {
			CreateStatement createStatement = (CreateStatement) model;
			result.addAll(new NamespaceElementProposalCollector().getProposals(this, createStatement.getType()));
		}
		return result;
	}

}
