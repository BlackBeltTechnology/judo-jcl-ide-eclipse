package hu.blackbelt.judo.jcl.ide.eclipse.sirius.module;

import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.eclipse.xtext.ui.editor.contentassist.IContentProposalProvider;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist.SiriusJclDslProposalProvider;
import hu.blackbelt.judo.meta.jcl.ui.AbstractJclDslUiModule;

/**
 * Use this class to register components to be used within the Eclipse IDE.
 */
public class SiriusJclDslUiModule extends AbstractJclDslUiModule {
	
	public SiriusJclDslUiModule(AbstractUIPlugin plugin) {
		super(plugin);
	}
	
	
	@Override
	public Class<? extends IContentProposalProvider> bindIContentProposalProvider() {
		return SiriusJclDslProposalProvider.class;
	}
	
}
