package hu.blackbelt.judo.jcl.ide.eclipse.sirius.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.model.ScriptBuilderProvider;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.IntegerExpression;
import hu.blackbelt.judo.meta.expression.LogicalExpression;
import hu.blackbelt.judo.meta.expression.StringExpression;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclAction;
import hu.blackbelt.judo.meta.script.builder.jcl.JclScriptBuildException;
import hu.blackbelt.judo.meta.script.builder.jcl.JclScriptBuildingError;

public class JclScriptBuildingValidator {

	public List<JclScriptBuildingValidationError> collectScriptBuildingErrors(JclAction call, EObject currentOperation,
			boolean resolveDerived) {
		List<JclScriptBuildingValidationError> errors = new ArrayList<>();
		ScriptBuilderProvider scriptBuilderProvider = new ScriptBuilderProvider(currentOperation.eContainer(),
				resolveDerived);
		try {
			scriptBuilderProvider.getScriptBuilder().createScript(call, scriptBuilderProvider.getTypeName(),
					((Operation) currentOperation).getName());
		} catch (JclScriptBuildException e) {
			if (!e.getErrors().isEmpty()) {
				for (JclScriptBuildingError error : e.getErrors()) {
					errors.add(new JclScriptBuildingValidationError(error.getDescription(), error.getJclObject()));
				}
			} else {
				errors.add(new JclScriptBuildingValidationError(e.getMessage(), e.getJclObject()));
			}
		} catch (Exception e) {
			errors.add(new JclScriptBuildingValidationError(e.getMessage() == null ? e.toString() : e.getMessage(), null));
		}
		return errors;
	}

}
