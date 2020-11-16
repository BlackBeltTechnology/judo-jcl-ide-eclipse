package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui;

import org.eclipse.core.runtime.Platform;
import org.osgi.framework.Bundle;

import com.google.inject.Injector;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.Activator;
import hu.blackbelt.judo.meta.jcl.ui.JclDslExecutableExtensionFactory;

public class SiriusJclExecutableExtensionFactory extends JclDslExecutableExtensionFactory {
	
	@Override
	protected Bundle getBundle() {
		return Platform.getBundle(Activator.PLUGIN_ID);
	}
	
	@Override
	protected Injector getInjector() {
		return Activator.getDefault().getInjector();
	}

}
