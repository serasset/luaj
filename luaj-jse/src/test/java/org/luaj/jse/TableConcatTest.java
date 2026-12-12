package org.luaj.jse;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.luaj.vm2.Globals;
import org.luaj.vm2.lib.jse.JsePlatform;

class TableConcatTest {

	private static String eval(String chunk) {
		Globals g = JsePlatform.standardGlobals();
		return g.load("return " + chunk).call().tojstring();
	}

	// Lua 5.1: luaL_optlstring/luaL_optint treat nil like an absent argument
	@Test
	void testNilArgumentsUseDefaults() {
		assertEquals("ab", eval("table.concat({'a','b'}, nil)"));
		assertEquals("a,b", eval("table.concat({'a','b'}, ',', nil)"));
		assertEquals("a,b", eval("table.concat({'a','b'}, ',', 1, nil)"));
		assertEquals("b", eval("table.concat({'a','b'}, nil, 2)"));
	}
}
