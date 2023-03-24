package hu.blackbelt.judo.jcl.ide.eclipse.sirius.internal;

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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.logging.Logger;

import org.eclipse.eef.EEFCustomWidgetDescription;
import org.eclipse.eef.EEFWidgetStyle;
import org.eclipse.eef.common.ui.api.IEEFFormContainer;
import org.eclipse.eef.core.api.EEFExpressionUtils;
import org.eclipse.eef.core.api.EditingContextAdapter;
import org.eclipse.eef.core.api.controllers.IEEFWidgetController;
import org.eclipse.eef.core.api.utils.EvalFactory;
import org.eclipse.eef.ide.ui.api.widgets.AbstractEEFWidgetLifecycleManager;
import org.eclipse.eef.ide.ui.api.widgets.EEFStyleHelper;
import org.eclipse.eef.ide.ui.api.widgets.EEFStyleHelper.IEEFTextStyleCallback;
import org.eclipse.eef.ide.ui.internal.widgets.EEFStyledTextStyleCallback;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.sirius.common.interpreter.api.IInterpreter;
import org.eclipse.sirius.common.interpreter.api.IVariableManager;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.FocusEvent;
import org.eclipse.swt.events.FocusListener;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.events.KeyListener;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.xtext.ui.editor.model.IXtextModelListener;

import com.google.inject.Injector;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.JclSiriusLanguageInjector;
import hu.blackbelt.judo.jcl.ide.eclipse.sirius.runtime.eef.ui.JclSiriusWidget;

public class JclSiriusEefLifecycleManager extends AbstractEEFWidgetLifecycleManager {

    private static final int LINECOUNT = 10;
    private static final String SET_VALUE = "setBody";
    private final Logger log = Logger.getLogger(JclSiriusEefLifecycleManager.class.getName());
    private Injector injector;

    private EEFCustomWidgetDescription description;
    private JclSiriusController controller;
    private JclSiriusWidget widget;
    private EObject currentOperation;
    private Consumer<Object> newValueConsumer;
    private IXtextModelListener modelListener;


    public JclSiriusEefLifecycleManager(EEFCustomWidgetDescription controlDescription, IVariableManager variableManager,
            IInterpreter interpreter, EditingContextAdapter editingContextAdapter) {
        super(variableManager, interpreter, editingContextAdapter);
        this.currentOperation = (EObject) variableManager.getVariables().get("self");
        this.description = controlDescription;
        this.injector = new JclSiriusLanguageInjector().getInjector();
    }

    @Override
    protected IEEFWidgetController getController() {
        return controller;
    }

    @Override
    protected EEFCustomWidgetDescription getWidgetDescription() {
        return description;
    }

    @Override
    protected void createMainControl(Composite parent, IEEFFormContainer formContainer) {
        widget = new JclSiriusWidget(currentOperation, parent, injector);
        GridData layoutData = new GridData(SWT.FILL, SWT.FILL, true, true);
        layoutData.heightHint = widget.getTextWidget().getLineHeight() * LINECOUNT;
        widget.getControl().setLayoutData(layoutData);
        controller = new JclSiriusController(description, variableManager, interpreter, editingContextAdapter);
    }

    @Override
    public void refresh() {
        if (!widget.isDirty() || widget.isNew()) {
            controller.refresh();
        }
        setEnabled(super.isEnabled());
    }

    @Override
    public void aboutToBeShown() {
        super.aboutToBeShown();
        newValueConsumer = (newValue) -> {
            widget.setValue((String)newValue);
        };
        controller.onNewValue(newValueConsumer);
        modelListener = (resource) -> {
            commit(widget.getText());
        };
        widget.getDocument().addModelListener(modelListener);
    }

    @Override
    public void aboutToBeHidden() {
        if (widget.isDirty()) {
            commit(widget.getText());
            widget.resetDirty();
        }

        controller.removeValueConsumer();
        newValueConsumer = null;

        super.aboutToBeHidden();
    }

    private void commit(String text) {
        editingContextAdapter.performModelChange(() -> {
            String operationText = controller.getDescription().getCustomExpressions().stream()
                .filter(exp -> SET_VALUE.equals(exp.getIdentifier()))
                .findAny()
                .map(exp -> exp.getCustomExpression()).get();
                String editExpression = operationText;
                Map<String, Object> variables = new LinkedHashMap<>();
                variables.putAll(variableManager.getVariables());
                variables.put(EEFExpressionUtils.EEFText.NEW_VALUE, text);
                EvalFactory.of(this.interpreter, variables).call(editExpression);
            });
    }

    @Override
    protected void setEnabled(boolean isEnabled) {
        widget.setEnabled(isEnabled);
    }

    @Override
    protected Control getValidationControl() {
        return widget.getControl();
    }

    @Override
    protected void setLabelFontStyle() {
        super.setLabelFontStyle();
        EEFStyleHelper styleHelper = this.getEEFStyleHelper();
        EEFWidgetStyle style = getWidgetDescription().getStyle();
        IEEFTextStyleCallback callback = new EEFStyledTextStyleCallback(this.label);
        if (style != null) {
            styleHelper.applyTextStyle(style.getLabelFontNameExpression(), style.getLabelFontSizeExpression(), style.getLabelFontStyleExpression(),
                    this.label.getFont(), style.getLabelBackgroundColorExpression(), style.getLabelForegroundColorExpression(), callback);
        }

    }

}
