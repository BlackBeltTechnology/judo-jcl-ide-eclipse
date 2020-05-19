package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.NamespaceElementProposalCollector;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;

public class ExtendedCallProposalProvider extends AbstractProposalProvider<ScriptProposalProviderContext> {

	public ExtendedCallProposalProvider(EObject model, ScriptProposalProviderContext context) {
		super(model, context);
	}

	@Override
	public List<Proposal> getProposals() {
		List<Proposal> result = new ArrayList<>();
		result.addAll(new LocalVariablesProposalCollector(1000).getProposals(context, 
				context.getContentAssistContext().getPreviousModel() == xtextModel ? null : context.getContentAssistContext().getPreviousModel()));
		result.addAll(new NamespaceElementProposalCollector(Arrays.asList(Package.class, TransferObjectType.class)).getProposals(context, null));
		return result;
	}

}
