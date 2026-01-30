package com.seamless.security.guardrail.dsl.spi;

import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.dsl.spec.ProhibitedLibrarySpec;

/**
 * 违规库工厂接口
 *
 * @author William Qin
 **/
public interface ProhibitedLibraryFactory extends ComponentFactory<ProhibitedLibrary, ProhibitedLibrarySpec> {

}
