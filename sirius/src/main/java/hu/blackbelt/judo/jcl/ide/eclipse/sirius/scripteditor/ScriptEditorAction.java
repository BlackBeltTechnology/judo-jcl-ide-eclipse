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

import java.util.Collection;
import java.util.Map;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.sirius.tools.api.ui.IExternalJavaAction;
import org.eclipse.sirius.viewpoint.DSemanticDecorator;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;

import hu.blackbelt.judo.meta.esm.operation.Operation;

public class ScriptEditorAction implements IExternalJavaAction {

    private static final String CURRENT_OPERATION = "currentOperation";

    @Override
    public void execute(Collection<? extends EObject> selections, Map<String, Object> parameters) {
        try {
            Operation op;
            if (parameters.containsKey(CURRENT_OPERATION)) {
                op = (Operation) parameters.get(CURRENT_OPERATION);
            } else {
                EObject selectedObject = selections.iterator().next();
                if (selectedObject instanceof Operation) {
                    op = (Operation) selectedObject;
                } else if (selectedObject instanceof DSemanticDecorator
                        && ((DSemanticDecorator)selectedObject).getTarget() instanceof Operation) {
                    op = (Operation) ((DSemanticDecorator)selectedObject).getTarget();
                } else {
                    throw new IllegalArgumentException("Selected object is not an operation");
                }
            }
            if (op != null) {
                IEditorInput scriptEditorInput = new ScriptEditorInput(op);
                PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage().openEditor(scriptEditorInput, "hu.blackbelt.judo.jcl.ide.eclipse.sirius.scripteditor.ScriptEditorPart");
            }
        } catch (PartInitException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean canExecute(Collection<? extends EObject> selections) {
        return true;
    }

}
