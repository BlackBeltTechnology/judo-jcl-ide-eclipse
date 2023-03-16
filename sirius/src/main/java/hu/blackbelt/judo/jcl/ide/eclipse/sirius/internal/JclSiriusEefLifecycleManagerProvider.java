package hu.blackbelt.judo.jcl.ide.eclipse.sirius.internal;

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

import org.eclipse.eef.EEFControlDescription;
import org.eclipse.eef.EEFCustomWidgetDescription;
import org.eclipse.eef.core.api.EditingContextAdapter;
import org.eclipse.eef.ide.ui.api.widgets.IEEFLifecycleManager;
import org.eclipse.eef.ide.ui.api.widgets.IEEFLifecycleManagerProvider;
import org.eclipse.sirius.common.interpreter.api.IInterpreter;
import org.eclipse.sirius.common.interpreter.api.IVariableManager;

public class JclSiriusEefLifecycleManagerProvider implements IEEFLifecycleManagerProvider {

    private static final String OPERATION_WIDGET_SUFFIX = "operationBody";

    @Override
    public boolean canHandle(EEFControlDescription controlDescription) {
        return (controlDescription instanceof EEFCustomWidgetDescription && controlDescription.getIdentifier() != null
                && controlDescription.getIdentifier().endsWith(OPERATION_WIDGET_SUFFIX));
    }

    @Override
    public IEEFLifecycleManager getLifecycleManager(EEFControlDescription controlDescription,
            IVariableManager variableManager, IInterpreter interpreter, EditingContextAdapter editingContextAdapter) {
        EEFCustomWidgetDescription description = (EEFCustomWidgetDescription) controlDescription;
        return new JclSiriusEefLifecycleManager(description, variableManager, interpreter, editingContextAdapter);
    }

}
