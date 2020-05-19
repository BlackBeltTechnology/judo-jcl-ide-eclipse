package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.ExpressionProposalProviderContext;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.type.Primitive;

public class PrimitiveProposalCollector {
	public List<Proposal> getProposals(ExpressionProposalProviderContext context, EObject model) {
		List<Proposal> result = new ArrayList<>();
		Model esmModel = context.getEsmModel();
		EsmUtils.getAllContents(esmModel, Primitive.class).forEach(primitive -> {
			result.add(new Proposal.Builder()
					.withText(primitive.getFQName())
					.withDisplayText(primitive.getName())
					.withPrefix(primitive.getFQName().replaceAll(primitive.getName()+"$", "")).build());
		});
		return result;
		
	}

}
