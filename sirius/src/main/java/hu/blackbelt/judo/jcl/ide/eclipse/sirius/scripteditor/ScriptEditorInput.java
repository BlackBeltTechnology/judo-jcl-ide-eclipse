package hu.blackbelt.judo.jcl.ide.eclipse.sirius.scripteditor;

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

import java.net.URL;

import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IPersistableElement;
import org.osgi.framework.Bundle;

import hu.blackbelt.judo.meta.esm.operation.Operation;

public class ScriptEditorInput implements IEditorInput {

    private final Operation operation;

    public ScriptEditorInput(Operation operation) {
        this.operation = operation;
    }

    @Override
    public <T> T getAdapter(Class<T> adapter) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public boolean exists() {
        return operation != null;
    }

    @Override
    public ImageDescriptor getImageDescriptor() {
        Bundle bundle = Platform.getBundle("hu.blackbelt.judo.meta.esm.designer");
        URL url = bundle.getEntry("icons/action.png");
        if (url != null) {
            return ImageDescriptor.createFromURL(url);
        } else {
            return ImageDescriptor.getMissingImageDescriptor();
        }
    }

    @Override
    public String getName() {
        return operation.getFQName();
    }

    @Override
    public IPersistableElement getPersistable() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public String getToolTipText() {
        // TODO Auto-generated method stub
        return null;
    }

    public Operation getOperation() {
        return operation;
    }

    @Override
    public boolean equals(Object obj) {
        return (obj instanceof ScriptEditorInput) &&
                operation.equals(((ScriptEditorInput)obj).getOperation());
    }

}
