package hu.blackbelt.judo.jcl.ide.eclipse.sirius;

import com.google.inject.Injector;

public class JclSiriusLanguageInjector {

    public Injector getInjector() {
        return Activator.getDefault().getInjector();
    }

}
