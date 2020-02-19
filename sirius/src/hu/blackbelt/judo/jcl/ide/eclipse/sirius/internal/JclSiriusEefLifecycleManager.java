package hu.blackbelt.judo.jcl.ide.eclipse.sirius.internal;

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
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;

import com.google.inject.Injector;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.JclSiriusLanguageInjector;
import hu.blackbelt.judo.jcl.ide.eclipse.sirius.runtime.eef.ui.JclSiriusWidget;

public class JclSiriusEefLifecycleManager extends AbstractEEFWidgetLifecycleManager {

	private static final String SET_VALUE = "setBody";
	private final Logger log = Logger.getLogger(JclSiriusEefLifecycleManager.class.getName());
	private Injector injector;

	private EEFCustomWidgetDescription description;
	private JclSiriusController controller;
	private JclSiriusWidget widget;
	private EObject self;
	private Consumer<Object> newValueConsumer;
	private Composite parent;

	public JclSiriusEefLifecycleManager(EEFCustomWidgetDescription controlDescription, IVariableManager variableManager,
			IInterpreter interpreter, EditingContextAdapter editingContextAdapter) {
		super(variableManager, interpreter, editingContextAdapter);
		this.self = (EObject) variableManager.getVariables().get("self");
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
		widget = new JclSiriusWidget(self, parent, injector);
		GridData layoutData = new GridData(SWT.FILL, SWT.FILL, true, true);
		layoutData.heightHint = widget.getTextWidget().getLineHeight() * 20;
		widget.getControl().setLayoutData(layoutData);
		controller = new JclSiriusController(description, variableManager, interpreter, editingContextAdapter);
	}
	
	@Override
	public void refresh() {
		if (widget.isDirty()) {
			commit(widget.getText());
			widget.resetDirty();
		}
		controller.refresh();
		setEnabled(super.isEnabled());
	}

	@Override
	public void aboutToBeShown() {
		super.aboutToBeShown();
		newValueConsumer = (newValue) -> {
			widget.setValue((String)newValue);
		};
		controller.onNewValue(newValueConsumer);
		widget.getControl().addFocusListener(new FocusListener() {
			
			@Override
			public void focusLost(FocusEvent e) {
				if (widget.isDirty()) {
					commit(widget.getText());
					widget.resetDirty();
				}
			}
			
			@Override
			public void focusGained(FocusEvent e) {
			}
		});
		widget.getControl().addKeyListener(new KeyListener() {
			
			@Override
			public void keyReleased(KeyEvent e) {
				if (widget.isDirty()) {
					commit(widget.getText());
					widget.resetDirty();
				}
			}
			
			@Override
			public void keyPressed(KeyEvent e) {
			}
		});
		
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
		widget.getControl().setEnabled(isEnabled);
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
