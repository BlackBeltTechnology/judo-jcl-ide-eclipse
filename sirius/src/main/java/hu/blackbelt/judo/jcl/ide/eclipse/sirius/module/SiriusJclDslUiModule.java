package hu.blackbelt.judo.jcl.ide.eclipse.sirius.module;

import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.eclipse.xtext.ide.editor.contentassist.antlr.IContentAssistParser;
import org.eclipse.xtext.ui.editor.contentassist.IContentProposalProvider;

import com.google.inject.Singleton;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist.SiriusJclDslProposalProvider;
import hu.blackbelt.judo.meta.jcl.ui.AbstractJclDslUiModule;
import hu.blackbelt.judo.meta.jcl.ide.contentassist.antlr.JclDslParser;

/**
 * Use this class to register components to be used within the Eclipse IDE.
 */
public class SiriusJclDslUiModule extends AbstractJclDslUiModule {

	@Singleton
	public static class MyParser extends JclDslParser {
		
		public MyParser() {
			System.out.println("Hello");
		}
		
	}
	
	public SiriusJclDslUiModule(AbstractUIPlugin plugin) {
		super(plugin);
	}

	@Override
	public Class<? extends IContentProposalProvider> bindIContentProposalProvider() {
		return SiriusJclDslProposalProvider.class;
	}

	@Override
	public Class<? extends IContentAssistParser> bindIContentAssistParser() {
		return MyParser.class;
	}

}
