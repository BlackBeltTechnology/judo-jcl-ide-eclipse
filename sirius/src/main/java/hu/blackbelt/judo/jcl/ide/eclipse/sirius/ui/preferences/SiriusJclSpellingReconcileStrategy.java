package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.preferences;

import org.eclipse.jface.preference.IPreferenceStore;
import org.eclipse.jface.text.source.ISourceViewer;
import org.eclipse.ui.texteditor.spelling.ISpellingProblemCollector;
import org.eclipse.xtext.ui.editor.model.ITokenTypeToPartitionTypeMapperExtension;
import org.eclipse.xtext.ui.editor.preferences.PreferenceStoreAccessImpl;
import org.eclipse.xtext.ui.editor.reconciler.IReconcileStrategyFactory;
import org.eclipse.xtext.ui.editor.reconciler.XtextSpellingReconcileStrategy;

import com.google.inject.Inject;

public class SiriusJclSpellingReconcileStrategy extends XtextSpellingReconcileStrategy {

	private ISpellingProblemCollector spellingProblemCollector;
	private IPreferenceStore preferenceStore;

	public static class Factory implements IReconcileStrategyFactory {
		
		// This is by default provided by Xtext for the grammar. This is used to access the Xtext-generated preferences page values.
		@Inject
		private PreferenceStoreAccessImpl preferenceStoreAccess;
		
		@Inject
		private ITokenTypeToPartitionTypeMapperExtension partitionMapperExtension;
		
		@Override
		public XtextSpellingReconcileStrategy create(ISourceViewer sourceViewer) {
			SiriusJclSpellingReconcileStrategy result = new SiriusJclSpellingReconcileStrategy(sourceViewer);
			result.setPartitionMapperExtension(partitionMapperExtension);
			result.setPreferenceStore(preferenceStoreAccess.getPreferenceStore());
			return result;
		}
	}

	public SiriusJclSpellingReconcileStrategy(ISourceViewer sourceViewer) {
		super(sourceViewer);
	}
	
	public void setPreferenceStore(IPreferenceStore preferenceStore) {
		this.preferenceStore = preferenceStore;
	}

	@Override
	protected ISpellingProblemCollector createSpellingProblemCollector() {
		// store our instance, because needed for checking if spelling is enabled, and the supertype's instance is not visible
		spellingProblemCollector = super.createSpellingProblemCollector();
		return spellingProblemCollector;
	}

	@Override
	protected boolean isSpellingEnabled() {
		return spellingProblemCollector != null && preferenceStore.getBoolean(SiriusJclValidatorConfigurationBlock.SPELL_CHECKING);
	}

}
