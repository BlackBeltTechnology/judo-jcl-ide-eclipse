package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.test

import com.google.inject.Inject
import com.google.inject.Provider
import hu.blackbelt.judo.jql.ide.eclipse.sirius.testsupport.SiriusContentAssistTestSupport
import hu.blackbelt.judo.meta.esm.namespace.Model
import java.io.InputStream
import org.eclipse.emf.common.util.URI
import org.eclipse.xtext.resource.IResourceFactory
import org.eclipse.xtext.resource.XtextResource
import org.eclipse.xtext.resource.XtextResourceSet
import org.eclipse.xtext.testing.InjectWith
import org.eclipse.xtext.testing.extensions.InjectionExtension
import org.eclipse.xtext.ui.testing.AbstractContentAssistTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.^extension.ExtendWith

/**
 * Eclipse plugin test for completion. 
 */
@ExtendWith(InjectionExtension)
@InjectWith(JclSiriusUiInjectorProvider)
class JclContentAssistTest extends AbstractContentAssistTest {

    val testModel = '''
        {
            "type Boolean": { name: "boolean" },
            "package package1": {
                "package package1_a": {
                    "entity E1": {
                        "member boolean1": { type: "boolean" }
                    },
                    "entity E2" : {
                        "member boolean2": { type: "boolean" }
                    }
                }
            },
            "package package2": {
            }
        }
    '''

    val helper = new SiriusContentAssistTestSupport();
    
    Model model

    @BeforeEach
    def void createModel() {
        model = helper.createModelFromJson(testModel)
//        model = createModelFromJson(testModel);
        var entityType = model.getElementByName("demo::package1::package1_a::E1")
//        currentElement = (entityType as EntityType).attributes.findFirst[it | it.name.equals("boolean1")]
    }

	@Test def void testImportCompletion() {
		newBuilder.append('var demo::').assertText('asdf')
	}
	
	   /*
     * We need to replace the default resource factory with the one provided by
     * the Sirius specific injector, so we need to inject resourceFactory and resourceSetProvider here.
     * Otherwise the existing implementations would just use the default parser etc. coming from the judo-meta-jcl module.
     * This way we can make it use the judo-jcl-ide-eclipse overrides.
     */
    @Inject
    Provider<XtextResourceSet> resourceSetProvider;

    @Inject
    IResourceFactory resourceFactory;
    
    override getResourceFor(InputStream stream) {
        val set = resourceSetProvider.get();
        super.initializeTypeProvider(set);
        val result = resourceFactory.createResource(URI.createURI("Test.jcl"))
        result.load(stream, null)
        set.resources.add(result)
        result as XtextResource
    }
	
}
