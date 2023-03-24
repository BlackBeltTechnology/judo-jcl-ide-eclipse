package hu.blackbelt.judo.jcl.ide.eclipse.sirius.runtime.eef.ui;

/*-
 * #%L
 * Judo :: Jcl :: Model :: JCL IDE Sirius Integration
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import org.eclipse.emf.ecore.EObject;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.jface.text.IDocumentExtension4;
import org.eclipse.jface.text.source.LineNumberRulerColumn;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.xtext.ui.editor.XtextSourceViewer;
import org.eclipse.xtext.ui.editor.embedded.EmbeddedEditor;
import org.eclipse.xtext.ui.editor.embedded.EmbeddedEditorFactory;
import org.eclipse.xtext.ui.editor.embedded.EmbeddedEditorModelAccess;
import org.eclipse.xtext.ui.editor.model.XtextDocument;

import com.google.inject.Inject;
import com.google.inject.Injector;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.validation.SiriusJclDslValidator;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.validation.SiriusJqlDslValidator;
import hu.blackbelt.judo.meta.jcl.validation.JclDslValidator;
import hu.blackbelt.judo.meta.jql.validation.JqlDslValidator;

public class JclSiriusWidget {

    @Inject
    private EmbeddedEditorFactory embeddedEditorFactory;

    private Injector injector;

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
            ((SiriusJclDslValidator)injector.getInstance(JclDslValidator.class)).refreshModel();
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
            sourceViewer.addVerticalRulerColumn(new LineNumberRulerColumn());
            StyledText textWidget = sourceViewer.getTextWidget();
            textWidget.setFont(JFaceResources.getTextFont());
            editorAccess = editor.createPartialEditor(true);
            editor.getViewer().setEditable(false);
        }
    }

    public Control getControl() {
        return editor != null ? editor.getViewer().getControl() : null;
    }

    public String getText() {
        XtextDocument document = getDocument();
        return document == null ? null : document.get();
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

    public void setEnabled(boolean isEnabled) {
        getControl().setEnabled(isEnabled);
    }

}
