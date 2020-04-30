package hu.blackbelt.judo.jcl.ide.eclipse.sirius.module;

import org.eclipse.xtext.parser.IParser;
import org.eclipse.xtext.service.SingletonBinding;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.validation.SiriusJclDslValidator;
import hu.blackbelt.judo.meta.jcl.JclDslRuntimeModule;
import hu.blackbelt.judo.meta.jcl.parser.antlr.JclDslParser;
import hu.blackbelt.judo.meta.jcl.validation.JclDslValidator;

public class SiriusJclDslRuntimeModule extends JclDslRuntimeModule {

	public static class MyJclDslParser extends JclDslParser {
		
		public MyJclDslParser() {
			System.out.println("Hello MyJclDslParser");
		}
		
	}
	
	@Override
	@SingletonBinding(eager=true)
	public Class<? extends JclDslValidator> bindJclDslValidator() {
		return SiriusJclDslValidator.class;
	}
	
	@Override
	@SingletonBinding(eager=true)
	public Class<? extends IParser> bindIParser() {
		return MyJclDslParser.class;
	}
	
}
