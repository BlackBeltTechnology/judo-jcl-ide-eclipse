package hu.blackbelt.judo.jcl.ide.eclipse.sirius.validation;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.xtext.validation.Check;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.validation.JqlExpressionBuildingValidator;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclAction;
import hu.blackbelt.judo.meta.jcl.validation.JclDslValidator;

public class SiriusJclDslValidator extends JclDslValidator {

	private Map<Resource, JclScriptBuildingValidator> validators = new ConcurrentHashMap<>();
	
	public SiriusJclDslValidator() {
	}

	@Check
	public void collectScriptBuildingErrors(JclAction call) {
		if (call.eContainer() == null) {
			EObject currentOperation = ResourceHelper.getCurrentProperty(call.eResource().getResourceSet());
			if (!validators.containsKey(call.eResource())) {
				validators.put(call.eResource(), new JclScriptBuildingValidator());
			}
			JclScriptBuildingValidator jclScriptBuildingValidator = validators.get(call.eResource());
			List<JclScriptBuildingValidationError> errors = jclScriptBuildingValidator.collectScriptBuildingErrors(call,
					currentOperation, false);
			for (JclScriptBuildingValidationError error : errors) {
				if (error.getSource() != null) {
					error(error.getDescription(), error.getSource(), null);
				} else {
					error(error.getDescription(), null);
				}
			}

		}
	}
	
	public void refreshModel() {
		validators.clear();
	}

}
