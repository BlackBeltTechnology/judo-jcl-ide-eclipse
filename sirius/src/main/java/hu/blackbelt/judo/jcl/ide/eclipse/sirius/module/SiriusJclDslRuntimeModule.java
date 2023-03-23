package hu.blackbelt.judo.jcl.ide.eclipse.sirius.module;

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

import org.eclipse.xtext.parser.IParser;
import org.eclipse.xtext.service.SingletonBinding;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.validation.SiriusJclDslValidator;
import hu.blackbelt.judo.meta.jcl.JclDslRuntimeModule;
import hu.blackbelt.judo.meta.jcl.parser.antlr.JclDslParser;
import hu.blackbelt.judo.meta.jcl.validation.JclDslValidator;

public class SiriusJclDslRuntimeModule extends JclDslRuntimeModule {

    @Override
    @SingletonBinding(eager=true)
    public Class<? extends JclDslValidator> bindJclDslValidator() {
        return SiriusJclDslValidator.class;
    }

    @Override
    @SingletonBinding(eager=true)
    public Class<? extends IParser> bindIParser() {
        return JclDslParser.class;
    }

}
