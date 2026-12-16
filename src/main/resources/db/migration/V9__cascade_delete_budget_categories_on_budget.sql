-- Remove a FK simples (redundante: a composta (budget_id, user_id) já garante
-- existência do budget e o mesmo dono) e recria a composta com ON DELETE CASCADE.
ALTER TABLE budget_categories
    DROP CONSTRAINT budget_categories_budget_id_fkey,
    DROP CONSTRAINT budget_categories_budget_id_user_id_fkey;

ALTER TABLE budget_categories
    ADD CONSTRAINT fk_budget_categories_budget_user
    FOREIGN KEY (budget_id, user_id) REFERENCES budgets(id, user_id)
    ON DELETE CASCADE;