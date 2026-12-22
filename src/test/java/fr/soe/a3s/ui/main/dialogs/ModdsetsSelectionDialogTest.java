package fr.soe.a3s.ui.main.dialogs;

import fr.soe.a3s.dto.EventDTO;
import fr.soe.a3s.ui.CheckBoxList;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModdsetsSelectionDialogTest {

    @Test
    void repositoryPanelStartsCollapsedAndCanBeExpandedWithoutLosingSelection() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            CheckBoxList repositories = new CheckBoxList();
            JCheckBox selectedRepository = new JCheckBox("Repository A");
            selectedRepository.setSelected(true);
            repositories.setListData(new JCheckBox[]{selectedRepository});
            JScrollPane scrollPane = new JScrollPane(repositories);
            ModdsetsSelectionDialog.CollapsiblePanel panel = new ModdsetsSelectionDialog.CollapsiblePanel(
                    "Repositories", scrollPane);

            assertFalse(panel.isExpanded());
            assertFalse(scrollPane.isVisible());
            assertEquals("Show repositories", panel.getToggleButton().getText());
            assertEquals(panel.getPreferredSize().height, panel.getMaximumSize().height);

            panel.getToggleButton().doClick();
            assertTrue(panel.isExpanded());
            assertTrue(scrollPane.isVisible());
            assertEquals("Hide repositories", panel.getToggleButton().getText());
            assertEquals(Integer.MAX_VALUE, panel.getMaximumSize().height);
            assertEquals(1, repositories.getSelectedItems().size());

            panel.getToggleButton().doClick();
            assertFalse(panel.isExpanded());
            assertFalse(scrollPane.isVisible());
            assertEquals("Show repositories", panel.getToggleButton().getText());
            assertEquals("Repository A", repositories.getSelectedItems().get(0));

            panel.getToggleButton().doClick();
            assertTrue(panel.isExpanded());
            assertEquals("Repository A", repositories.getSelectedItems().get(0));
        });
    }

    @Test
    void eventGroupsAreSortedCollapsibleAndKeepEventsFromDuplicateNamesDistinct() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            EventDTO repositoryAEvent = event("Shared event", "Repository A");
            EventDTO repositoryBEvent = event("Shared event", "Repository B");
            EventDTO repositoryAFirstEvent = event("Alpha", "Repository A");
            EventDTO repositoryBFirstEvent = event("Beta", "Repository B");

            ModdsetsSelectionDialog.EventsPanel eventsPanel = new ModdsetsSelectionDialog.EventsPanel();
            eventsPanel.addRepositoryEvents("Repository B", Arrays.asList(repositoryBEvent, repositoryBFirstEvent));
            eventsPanel.addRepositoryEvents("Repository Empty", List.of());
            eventsPanel.addRepositoryEvents("Repository A", Arrays.asList(repositoryAEvent, repositoryAFirstEvent));

            List<ModdsetsSelectionDialog.EventRepositoryGroup> groups = eventsPanel.getGroups();
            assertEquals(2, groups.size());
            ModdsetsSelectionDialog.EventRepositoryGroup repositoryAGroup = groups.get(0);
            ModdsetsSelectionDialog.EventRepositoryGroup repositoryBGroup = groups.get(1);
            assertEquals("Repository A", repositoryAGroup.getRepositoryName());
            assertEquals("Repository B", repositoryBGroup.getRepositoryName());
            assertEquals(List.of("Alpha", "Shared event"), repositoryAGroup.getEvents().stream()
                    .map(EventDTO::getName).toList());
            assertEquals(List.of("Beta", "Shared event"), repositoryBGroup.getEvents().stream()
                    .map(EventDTO::getName).toList());
            assertFalse(repositoryAGroup.isExpanded());
            assertFalse(repositoryBGroup.isExpanded());

            repositoryAGroup.getEventCheckBox(1).setSelected(true);
            repositoryBGroup.getEventCheckBox(1).setSelected(true);
            repositoryAGroup.getToggleButton().doClick();

            assertTrue(repositoryAGroup.isExpanded());
            assertFalse(repositoryBGroup.isExpanded());
            assertEquals(2, eventsPanel.getSelectedEvents().size());
            assertSame(repositoryAEvent, eventsPanel.getSelectedEvents().get(0));
            assertSame(repositoryBEvent, eventsPanel.getSelectedEvents().get(1));

            repositoryAGroup.getToggleButton().doClick();
            assertFalse(repositoryAGroup.isExpanded());
            assertTrue(repositoryAGroup.getEventCheckBox(1).isSelected());

            eventsPanel.clearGroups();
            assertTrue(eventsPanel.getGroups().isEmpty());
            assertEquals(0, eventsPanel.getComponentCount());
            eventsPanel.addRepositoryEvents("Repository C", List.of(event("Event C", "Repository C")));
            assertEquals(1, eventsPanel.getGroups().size());
            assertEquals("Repository C", eventsPanel.getGroups().get(0).getRepositoryName());
        });
    }

    private EventDTO event(String name, String repositoryName) {
        EventDTO event = new EventDTO();
        event.setName(name);
        event.setRepositoryName(repositoryName);
        return event;
    }
}
