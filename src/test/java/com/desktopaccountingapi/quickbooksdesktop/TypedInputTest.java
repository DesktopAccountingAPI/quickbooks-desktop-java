package com.desktopaccountingapi.quickbooksdesktop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.desktopaccountingapi.quickbooksdesktop.core.Confirm;
import com.desktopaccountingapi.quickbooksdesktop.models.AssignToObject;
import com.desktopaccountingapi.quickbooksdesktop.models.BatchBillCreateInput;
import com.desktopaccountingapi.quickbooksdesktop.models.BatchItemReceiptCreateInput;
import com.desktopaccountingapi.quickbooksdesktop.models.BillCreateInput;
import com.desktopaccountingapi.quickbooksdesktop.models.CustomFieldDefinition;
import com.desktopaccountingapi.quickbooksdesktop.models.CustomFieldOperation;
import com.desktopaccountingapi.quickbooksdesktop.models.CustomFieldValueInput;
import com.desktopaccountingapi.quickbooksdesktop.models.CustomFieldValueInputFields;
import com.desktopaccountingapi.quickbooksdesktop.models.CustomerDeleteParams;
import com.desktopaccountingapi.quickbooksdesktop.models.CustomerMergeInput;
import com.desktopaccountingapi.quickbooksdesktop.models.ItemLineCreateInput;
import com.desktopaccountingapi.quickbooksdesktop.models.ItemLineCreateInputFields;
import com.desktopaccountingapi.quickbooksdesktop.models.ItemReceiptCreateInput;
import com.desktopaccountingapi.quickbooksdesktop.models.Lead;
import com.desktopaccountingapi.quickbooksdesktop.models.LeadStatus;
import com.desktopaccountingapi.quickbooksdesktop.models.LinkToTransactionLineCreateInput;
import com.desktopaccountingapi.quickbooksdesktop.models.ListMergeInputFields;
import com.desktopaccountingapi.quickbooksdesktop.models.PurchaseItemLineCreateInput;
import com.desktopaccountingapi.quickbooksdesktop.models.TransactionCustomFieldValueInput;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Gap G4: confirm required by the constructor, typed open enums, shared input interfaces. */
class TypedInputTest {
    @Test
    void deleteParametersTakeConfirmYes() {
        CustomerDeleteParams p = new CustomerDeleteParams(Confirm.YES);
        assertEquals(Boolean.TRUE, p.confirm());
        assertEquals("[confirm=true]", p.queryPairs().toString());
        assertThrows(IllegalArgumentException.class, () -> new CustomerDeleteParams(null));
    }

    @Test
    void mergeInputTakesConfirmYesAndSharesAnInterface() {
        CustomerMergeInput input = new CustomerMergeInput("1", "80000002-1", "2", Confirm.YES);
        assertEquals("{\"confirm\":true,\"revisionNumber\":\"1\",\"mergeIntoId\":\"80000002-1\",\"mergeIntoRevisionNumber\":\"2\"}", input.toJson());
        ListMergeInputFields shared = input;
        assertEquals("80000002-1", shared.mergeIntoId());
        assertEquals(Boolean.TRUE, shared.confirm());
    }

    @Test
    void openEnumsAreTypedAndKeepUnknownValues() {
        assertSame(LeadStatus.HOT, LeadStatus.of("hot"));
        assertEquals(LeadStatus.Known.HOT, LeadStatus.HOT.known());
        LeadStatus future = LeadStatus.of("lukewarm");
        assertFalse(future.isKnown());
        assertEquals(LeadStatus.Known.UNRECOGNIZED, future.known());
        assertEquals("lukewarm", future.value());
        Lead lead = Lead.parse("{\"id\":\"1\",\"objectType\":\"qbd_lead\",\"status\":\"lukewarm\"}");
        assertEquals(future, lead.status());
        assertTrue(lead.toJson().contains("\"status\":\"lukewarm\""));
        CustomFieldDefinition definition = CustomFieldDefinition.parse("{\"assignToObjects\":[\"customer\",\"invoice\"]}");
        assertEquals(Arrays.asList(AssignToObject.CUSTOMER, AssignToObject.INVOICE), definition.assignToObjects());
    }

    @Test
    void customFieldValueInputsShareAnInterface() {
        CustomFieldValueInputFields list = new CustomFieldValueInput(CustomFieldOperation.UPDATE, "Region").value("West");
        CustomFieldValueInputFields transaction = new TransactionCustomFieldValueInput(CustomFieldOperation.UPDATE, "Region").value("West").transactionLineId("1-1");
        assertEquals(list.name(), transaction.name());
        assertEquals(list.operation(), transaction.operation());
        assertEquals("{\"operation\":\"update\",\"name\":\"Region\",\"value\":\"West\"}", ((CustomFieldValueInput) list).toJson());
    }

    private static final String PLAIN = "{\"itemId\":\"80000001-1\",\"quantity\":1}";
    private static final String LINKED = "{\"quantity\":2,\"linkToTransactionLine\":{\"transactionId\":\"PO-1\",\"transactionLineId\":\"PO-1-L2\"}}";

    /** Bills and item receipts: old itemLines lists keep working; purchaseItemLines mixes in purchase-order linked lines. */
    @Test
    void billAndItemReceiptItemLinesTakeOldAndMixedLists() {
        ItemLineCreateInput plain = new ItemLineCreateInput().itemId("80000001-1").quantity(1);
        PurchaseItemLineCreateInput linked = new PurchaseItemLineCreateInput().quantity(2).linkToTransactionLine(new LinkToTransactionLineCreateInput("PO-1", "PO-1-L2"));
        List<ItemLineCreateInput> old = Arrays.asList(plain);

        BillCreateInput bill = new BillCreateInput("V-1").itemLines(old);
        assertEquals("{\"vendorId\":\"V-1\",\"itemLines\":[" + PLAIN + "]}", bill.toJson());
        assertEquals(old, bill.itemLines());

        bill.purchaseItemLines(Arrays.asList(plain, linked));
        assertEquals("{\"vendorId\":\"V-1\",\"itemLines\":[" + PLAIN + "," + LINKED + "]}", bill.toJson());
        List<ItemLineCreateInputFields> mixed = bill.purchaseItemLines();
        assertSame(plain, mixed.get(0));
        assertSame(linked, mixed.get(1));
        assertNull(((PurchaseItemLineCreateInput) mixed.get(1)).itemId());
        assertThrows(IllegalStateException.class, bill::itemLines);
        assertEquals("{\"operationId\":\"qbd.bills.create\",\"body\":" + bill.toJson() + "}", new BatchBillCreateInput(bill).toJson());

        // The last assignment replaces the whole list, through either name.
        bill.itemLines(old);
        assertEquals(old, bill.itemLines());
        assertEquals("{\"vendorId\":\"V-1\",\"itemLines\":[" + PLAIN + "]}", bill.toJson());

        ItemReceiptCreateInput receipt = new ItemReceiptCreateInput("V-1").purchaseItemLines(Arrays.asList(plain, linked));
        assertEquals("{\"vendorId\":\"V-1\",\"itemLines\":[" + PLAIN + "," + LINKED + "]}", receipt.toJson());
        assertThrows(IllegalStateException.class, receipt::itemLines);
        assertEquals("{\"operationId\":\"qbd.itemReceipts.create\",\"body\":" + receipt.toJson() + "}", new BatchItemReceiptCreateInput(receipt).toJson());
        assertTrue(receipt.isSet("itemLines"));
    }
}
