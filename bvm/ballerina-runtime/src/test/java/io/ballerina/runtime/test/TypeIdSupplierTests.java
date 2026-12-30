/*
 *  Copyright (c) 2026, WSO2 LLC. (http://www.wso2.com).
 *
 *  WSO2 LLC. licenses this file to you under the Apache License,
 *  Version 2.0 (the "License"); you may not use this file except
 *  in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing,
 *  software distributed under the License is distributed on an
 *  "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 *  KIND, either express or implied.  See the License for the
 *  specific language governing permissions and limitations
 *  under the License.
 */

package io.ballerina.runtime.test;

import io.ballerina.runtime.api.types.PredefinedTypes;
import io.ballerina.runtime.internal.TypeChecker;
import io.ballerina.runtime.internal.types.BFiniteType;
import io.ballerina.runtime.internal.types.TypeIdSupplier;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Set;

/**
 * Test cases for {@link TypeIdSupplier}.
 */
public class TypeIdSupplierTests {

    @Test
    void testAnonTypesShareIdButAreNotTreatedAsEqual() {
        BFiniteType small = new BFiniteType(null, null, Set.of(1L), 0);
        BFiniteType large = new BFiniteType(null, null, Set.of(1L << 40), 0);

        Assert.assertEquals(small.typeId(), TypeIdSupplier.ANON_ID);
        Assert.assertEquals(large.typeId(), TypeIdSupplier.ANON_ID);
        // Repeat to make sure that one result is never served for another type with the same id.
        for (int i = 0; i < 3; i++) {
            Assert.assertFalse(TypeChecker.checkIsType(small, large));
            Assert.assertTrue(TypeChecker.checkIsType(small, PredefinedTypes.TYPE_INT_SIGNED_32));
            Assert.assertFalse(TypeChecker.checkIsType(large, PredefinedTypes.TYPE_INT_SIGNED_32));
        }
    }

    @Test
    void testTypedescsOfAnonTypesShareIdButAreNotTreatedAsEqual() {
        var small = TypeChecker.getType(TypeChecker.getTypedesc(1L));
        var large = TypeChecker.getType(TypeChecker.getTypedesc(1L << 40));

        Assert.assertTrue(TypeChecker.checkIsType(small, small));
        Assert.assertFalse(TypeChecker.checkIsType(small, large));
    }
}
