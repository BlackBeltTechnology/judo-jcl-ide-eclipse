package hu.blackbelt.judo.jcl.ide.eclipse.sirius.scripteditor;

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

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.transaction.NotificationFilter;
import org.eclipse.emf.transaction.RecordingCommand;
import org.eclipse.emf.transaction.ResourceSetChangeEvent;
import org.eclipse.emf.transaction.ResourceSetListener;
import org.eclipse.emf.transaction.RollbackException;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.emf.transaction.util.TransactionUtil;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.jface.text.ITextListener;
import org.eclipse.jface.text.TextEvent;
import org.eclipse.jface.text.source.LineNumberRulerColumn;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IEditorSite;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.part.EditorPart;
import org.eclipse.xtext.ui.editor.XtextSourceViewer;
import org.eclipse.xtext.ui.editor.contentassist.IContentProposalProvider;
import org.eclipse.xtext.ui.editor.embedded.EmbeddedEditor;
import org.eclipse.xtext.ui.editor.embedded.EmbeddedEditorFactory;
import org.eclipse.xtext.ui.editor.embedded.EmbeddedEditorModelAccess;

import com.google.inject.Injector;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.JclSiriusLanguageInjector;
import hu.blackbelt.judo.jcl.ide.eclipse.sirius.runtime.eef.ui.JclSiriusEditedResourceProvider;
import hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist.SiriusJclDslProposalProvider;
import hu.blackbelt.judo.jcl.ide.eclipse.sirius.validation.SiriusJclDslValidator;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.jcl.validation.JclDslValidator;

public class ScriptEditorPart extends EditorPart implements ResourceSetListener {

    private Composite parent;

    private EmbeddedEditor editor;
    private EmbeddedEditorModelAccess editorAccess;
    private JclSiriusEditedResourceProvider editedResourceProvider;
    private Operation currentOperation;

    private Injector injector;

    @Override
    public void doSave(IProgressMonitor monitor) {
        TransactionalEditingDomain domain = TransactionUtil.getEditingDomain(currentOperation);
        domain.getCommandStack().execute(new RecordingCommand(domain) {
            @Override
            protected void doExecute() {
                currentOperation.setBody(getText());
                firePropertyChange(PROP_DIRTY);
            }
        });
    }

    @Override
    public void doSaveAs() {
        // TODO Auto-generated method stub
    }

    @Override
    public void init(IEditorSite site, IEditorInput input) throws PartInitException {
        setSite(site);
        setInput(input);
    }

    @Override
    public boolean isDirty() {
        return !currentOperation.getBody().equals(getText());
    }

    @Override
    public boolean isSaveAsAllowed() {
        return isDirty();
    }

    @Override
    public void createPartControl(Composite parent) {
        this.parent = parent;
        this.currentOperation = getEditorInput().getOperation();
        injector = new JclSiriusLanguageInjector().getInjector();
        EmbeddedEditorFactory factory = injector.getInstance(EmbeddedEditorFactory.class);
        editedResourceProvider = new JclSiriusEditedResourceProvider(currentOperation, injector);
        ((SiriusJclDslValidator) injector.getInstance(JclDslValidator.class)).refreshModel();
        ((SiriusJclDslProposalProvider) injector.getInstance(IContentProposalProvider.class)).refreshModel();
        editor = factory.newEditor(this.editedResourceProvider).showErrorAndWarningAnnotations().withParent(parent);
        XtextSourceViewer sourceViewer = editor.getViewer();
        sourceViewer.addVerticalRulerColumn(new LineNumberRulerColumn());
        StyledText textWidget = sourceViewer.getTextWidget();
        textWidget.setFont(JFaceResources.getTextFont());
        editorAccess = editor.createPartialEditor();
        editorAccess.updateModel(currentOperation.getBody());
        editor.getViewer().setSelectedRange(0, 0);
        setPartName(currentOperation.getFQName());
        editor.getViewer().addTextListener(new ITextListener() {
            @Override
            public void textChanged(TextEvent event) {
                ScriptEditorPart.this.firePropertyChange(PROP_DIRTY);
            }
        });
        setTitleImage(getEditorInput().getImageDescriptor().createImage());
        TransactionalEditingDomain domain = TransactionUtil.getEditingDomain(currentOperation);
        domain.addResourceSetListener(this);
    }

    @Override
    public void setFocus() {
        parent.setFocus();
    }

    public String getText() {
        StyledText textWidget = getTextWidget();
        return textWidget != null ? textWidget.getText() : null;
    }

    public StyledText getTextWidget() {
        return editor != null ? editor.getViewer().getTextWidget() : null;
    }

    @Override
    public ScriptEditorInput getEditorInput() {
        return (ScriptEditorInput) super.getEditorInput();
    }

    @Override
    public NotificationFilter getFilter() {
        return null;
    }

    @Override
    public boolean isAggregatePrecommitListener() {
        return true;
    }

    @Override
    public boolean isPostcommitOnly() {
        return false;
    }

    @Override
    public boolean isPrecommitOnly() {
        return false;
    }

    @Override
    public void resourceSetChanged(ResourceSetChangeEvent event) {
        ((SiriusJclDslValidator) injector.getInstance(JclDslValidator.class)).refreshModel();
        ((SiriusJclDslProposalProvider) injector.getInstance(IContentProposalProvider.class)).refreshModel();
        editor.getDocument().getValidationJob().schedule();
        setPartName(currentOperation.getFQName());
    }

    @Override
    public Command transactionAboutToCommit(ResourceSetChangeEvent event) throws RollbackException {
        boolean isRootTransaction = event.getTransaction().getParent() == null;
        if (isRootTransaction) {
            for (Notification notification : event.getNotifications()) {
                if (notification.getEventType() == Notification.REMOVE
                        && editedResourceProvider.getCurrentOperation().equals(notification.getOldValue())) {
                    event.getEditingDomain().removeResourceSetListener(this);
                    getSite().getPage().closeEditor(this, false);
                    return null;
                }
            }
            return editedResourceProvider.refreshModel();
        } else {
            return null;
        }
    }

    @Override
    public void dispose() {
        TransactionalEditingDomain domain = TransactionUtil.getEditingDomain(currentOperation);
        if (domain != null) {
            domain.removeResourceSetListener(this);
        }
        injector = null;
        currentOperation = null;
        editor = null;
        editorAccess = null;
        editedResourceProvider = null;
    }
}
