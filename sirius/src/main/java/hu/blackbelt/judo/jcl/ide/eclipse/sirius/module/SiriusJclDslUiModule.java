package hu.blackbelt.judo.jcl.ide.eclipse.sirius.module;

import org.eclipse.jface.internal.text.html.HTMLTextPresenter;
import org.eclipse.jface.text.DefaultInformationControl;
import org.eclipse.jface.text.IInformationControl;
import org.eclipse.jface.text.IInformationControlCreator;
import org.eclipse.jface.text.contentassist.ContentAssistant;
import org.eclipse.jface.text.source.ISourceViewer;
import org.eclipse.jface.text.source.SourceViewerConfiguration;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.eclipse.xtext.service.SingletonBinding;
import org.eclipse.xtext.ui.editor.contentassist.DefaultContentAssistantFactory;
import org.eclipse.xtext.ui.editor.contentassist.IContentProposalProvider;
import org.eclipse.xtext.ui.editor.contentassist.RepeatedContentAssistProcessor;
import org.eclipse.xtext.ui.editor.reconciler.IReconcileStrategyFactory;
import org.eclipse.xtext.ui.validation.AbstractValidatorConfigurationBlock;

import com.google.inject.Binder;
import com.google.inject.Singleton;
import com.google.inject.name.Names;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist.SiriusJclDslProposalProvider;
import hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.preferences.SiriusJclSpellingReconcileStrategy;
import hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.preferences.SiriusJclValidatorConfigurationBlock;
import hu.blackbelt.judo.meta.jcl.ui.AbstractJclDslUiModule;

/**
 * Use this class to register components to be used within the Eclipse IDE.
 */
public class SiriusJclDslUiModule extends AbstractJclDslUiModule {

	public SiriusJclDslUiModule(AbstractUIPlugin plugin) {
		super(plugin);
	}

	@Override
	@SingletonBinding(eager = true)
	public Class<? extends IContentProposalProvider> bindIContentProposalProvider() {
		return SiriusJclDslProposalProvider.class;
	}

	public java.lang.Class<? extends org.eclipse.jface.text.contentassist.IContentAssistProcessor> bindIContentAssistProcessor() {
		return RepeatedContentAssistProcessor.class;
	};
	
	public java.lang.Class<? extends org.eclipse.xtext.ui.editor.contentassist.IContentAssistantFactory> bindIContentAssistantFactory() {
		return JclContentAssistantFactory.class;		
	};
	
	public static class JclContentAssistantFactory extends DefaultContentAssistantFactory {
		@Override
		protected void configureContentAssistant(ContentAssistant assistant, SourceViewerConfiguration configuration,
				ISourceViewer sourceViewer) {
			super.configureContentAssistant(assistant, configuration, sourceViewer);
			assistant.setInformationControlCreator(new IInformationControlCreator() {

				@Override
				public IInformationControl createInformationControl(Shell parent) {
					return new DefaultInformationControl(parent, new HTMLTextPresenter(false));
				}
			});
		}
	}
	
	public Class<? extends AbstractValidatorConfigurationBlock> bindAbstractValidatorConfigurationBlock() {
		return SiriusJclValidatorConfigurationBlock.class;
	} 
	
	public void configureSpellChecker(Binder binder) {
		binder.bind(IReconcileStrategyFactory.class).annotatedWith(Names.named("spellChecker")) //$NON-NLS-1$
		.to(SiriusJclSpellingReconcileStrategy.Factory.class);
	}
 

}
