package hu.blackbelt.judo.jcl.ide.eclipse.sirius.module;

import org.eclipse.xtext.service.SingletonBinding;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.validation.SiriusJclDslValidator;
import hu.blackbelt.judo.meta.jcl.JclDslRuntimeModule;
import hu.blackbelt.judo.meta.jcl.validation.JclDslValidator;

public class SiriusJclDslRuntimeModule extends JclDslRuntimeModule {

	@Override
	@SingletonBinding(eager=true)
	public Class<? extends JclDslValidator> bindJclDslValidator() {
		return SiriusJclDslValidator.class;
	}
	
}
