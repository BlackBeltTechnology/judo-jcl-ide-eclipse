package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui;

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
