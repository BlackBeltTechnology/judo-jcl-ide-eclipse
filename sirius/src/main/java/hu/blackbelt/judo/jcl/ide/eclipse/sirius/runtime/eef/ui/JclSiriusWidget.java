package hu.blackbelt.judo.jcl.ide.eclipse.sirius.runtime.eef.ui;

import org.eclipse.eef.core.api.EditingContextAdapter;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.jface.text.IDocumentExtension4;
import org.eclipse.jface.text.source.LineNumberRulerColumn;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.xtext.ui.editor.XtextSourceViewer;
import org.eclipse.xtext.ui.editor.embedded.EmbeddedEditor;
import org.eclipse.xtext.ui.editor.embedded.EmbeddedEditorFactory;
import org.eclipse.xtext.ui.editor.embedded.EmbeddedEditorModelAccess;
import org.eclipse.xtext.ui.editor.model.XtextDocument;

import com.google.inject.Binder;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Module;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.model.ScriptBuilderProvider;
import hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist.SiriusJclDslProposalProvider;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.impl.OperationImpl;
import hu.blackbelt.judo.meta.jcl.ui.contentassist.JclDslProposalProvider;

public class JclSiriusWidget {

	@Inject
	private EmbeddedEditorFactory embeddedEditorFactory;

	private Injector injector;
	private int lineCount = 20;

	private EmbeddedEditor editor;
	private EmbeddedEditorModelAccess editorAccess;
	private JclSiriusEditedResourceProvider editedResourceProvider;
	private EObject currentOperation;
	
	private long modificationStamp = IDocumentExtension4.UNKNOWN_MODIFICATION_STAMP;

	private Composite parent;

	public JclSiriusWidget(EObject currentOperation, Composite parent, Injector injector) {
		this.currentOperation = currentOperation;
		this.parent = parent;
		this.injector = injector;
		injector.injectMembers(this);
		createEditor();
	}

	public void setValue(String newValue) {
		if (newValue != null) {
			this.editorAccess.updateModel(newValue);
			resetDirty();
		}
	}

	public void resetDirty() {
		this.modificationStamp = retrieveModificationStamp();
	}
	
	public boolean isNew() {
		return modificationStamp == -1;
	}

	private long retrieveModificationStamp() {
		return this.editor.getDocument().getModificationStamp();
	}

	public boolean isDirty() {
		return modificationStamp != -1 && modificationStamp != retrieveModificationStamp();
	}

	private void createEditor() {
		if (editor == null) {
			editedResourceProvider = new JclSiriusEditedResourceProvider(currentOperation, injector);
			editor = embeddedEditorFactory.newEditor(this.editedResourceProvider).showErrorAndWarningAnnotations().withParent(parent);
			XtextSourceViewer sourceViewer = editor.getViewer();
			sourceViewer.setData("currentOperation", currentOperation);
			sourceViewer.addVerticalRulerColumn(new LineNumberRulerColumn());
			StyledText textWidget = sourceViewer.getTextWidget();
			textWidget.setFont(JFaceResources.getTextFont());
			editorAccess = editor.createPartialEditor(true);
		}
	}

	public Control getControl() {
		return editor != null ? editor.getViewer().getControl() : null;
	}

	public String getText() {
		StyledText textWidget = getTextWidget();
		return textWidget != null ? textWidget.getText() : null;
	}

	public StyledText getTextWidget() {
		return editor != null ? editor.getViewer().getTextWidget() : null;
	}
	
	public XtextDocument getDocument() {
		return editor == null ? null : editor.getDocument();
	}

	public void dispose() {		
		getTextWidget().dispose();
	}

}
