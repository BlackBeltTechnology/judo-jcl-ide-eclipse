package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.test;

import org.eclipse.xtext.testing.IInjectorProvider;

import com.google.inject.Injector;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.Activator;

public class JclSiriusUiInjectorProvider implements IInjectorProvider {
	
	@Override
	public Injector getInjector() {
		Injector result = Activator.getDefault().getInjector();
		System.out.println("Returning " + result);
		return result;
	}

}
