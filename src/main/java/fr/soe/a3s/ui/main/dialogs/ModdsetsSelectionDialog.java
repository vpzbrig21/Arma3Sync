package fr.soe.a3s.ui.main.dialogs;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.BevelBorder;

import fr.soe.a3s.dto.EventDTO;
import fr.soe.a3s.dto.RepositoryDTO;
import fr.soe.a3s.service.RepositoryService;
import fr.soe.a3s.ui.AbstractDialog;
import fr.soe.a3s.ui.CheckBoxList;
import fr.soe.a3s.ui.Facade;

public class ModdsetsSelectionDialog extends AbstractDialog {

	private CheckBoxList listRepositories;
	private EventsPanel eventGroupsPanel;
	private final RepositoryService repositoryService = new RepositoryService();
	private List<RepositoryDTO> repositoryDTOs = new ArrayList<>();

	public ModdsetsSelectionDialog(Facade facade) {
		super(facade, "Modsets", true);
		setResizable(true);

		{
			buttonOK.setPreferredSize(buttonCancel.getPreferredSize());
			getRootPane().setDefaultButton(buttonOK);
		}
		{
			JPanel centerPanel = new JPanel();
			GridLayout grid1 = new GridLayout(1, 1);
			centerPanel.setLayout(grid1);
			this.add(centerPanel, BorderLayout.CENTER);

			JScrollPane scrollPane1;
			{
				listRepositories = new CheckBoxList();
				scrollPane1 = new JScrollPane(listRepositories);
				scrollPane1.setColumnHeader(null);
				scrollPane1.setBorder(BorderFactory
						.createEtchedBorder(BevelBorder.LOWERED));
			}
			JPanel repositoriesPanel = new CollapsiblePanel(
					"Get addon group from Repository", scrollPane1);

			JPanel eventsPanel = new JPanel();
			eventsPanel.setLayout(new BorderLayout());
			{
				eventsPanel.setBorder(BorderFactory.createTitledBorder(
						BorderFactory.createEtchedBorder(),
						"Get addon group from Event"));
				eventGroupsPanel = new EventsPanel();
				JScrollPane scrollPane2 = new JScrollPane(eventGroupsPanel);
				scrollPane2.setColumnHeader(null);
				scrollPane2.setBorder(BorderFactory
						.createEtchedBorder(BevelBorder.LOWERED));
				eventsPanel.add(scrollPane2, BorderLayout.CENTER);
			}

			Box vertBox = Box.createVerticalBox();
			vertBox.add(Box.createVerticalStrut(10));
			vertBox.add(repositoriesPanel);
			vertBox.add(Box.createVerticalStrut(10));
			vertBox.add(eventsPanel);
			vertBox.add(Box.createVerticalStrut(5));
			centerPanel.add(vertBox);
		}

		this.setMinimumSize(new Dimension(400, 430));
		this.pack();
		this.setLocationRelativeTo(facade.getMainPanel());
	}

	public void init() {

		repositoryDTOs = repositoryService.getRepositories();

		Collections.sort(repositoryDTOs);

		JCheckBox[] tab1 = new JCheckBox[repositoryDTOs.size()];
		for (int i = 0; i < repositoryDTOs.size(); i++) {
			String repositoryName = repositoryDTOs.get(i).getName();
			JCheckBox checkBox = new JCheckBox();
			checkBox.setText(repositoryName);
			tab1[i] = checkBox;
		}
		listRepositories.setListData(tab1);

		eventGroupsPanel.clearGroups();
		for (RepositoryDTO repositoryDTO : repositoryDTOs) {
			List<EventDTO> events = repositoryService.getEvents(repositoryDTO
					.getName());
			eventGroupsPanel.addRepositoryEvents(repositoryDTO.getName(), events);
		}
	}

	@Override
	protected void buttonOKPerformed() {

		List<RepositoryDTO> selectedRepositoryDTOs = new ArrayList<RepositoryDTO>();
		for (int i = 0; i < listRepositories.getSelectedItems().size(); i++) {
			String name = listRepositories.getSelectedItems().get(i);
			for (RepositoryDTO repositoryDTO : repositoryDTOs) {
				if (repositoryDTO.getName().equals(name)) {
					selectedRepositoryDTOs.add(repositoryDTO);
					break;
				}
			}
		}

		List<EventDTO> selectedEventDTOs = eventGroupsPanel.getSelectedEvents();

		{
			List<String> repositoryNames = new ArrayList<String>();
			for (RepositoryDTO repositoryDTO : selectedRepositoryDTOs) {
				repositoryNames.add(repositoryDTO.getName());
			}
			if (!repositoryNames.isEmpty()) {
				facade.getAddonsPanel().getGroupManager()
						.addGroupFromRepository(repositoryNames, false);
			}
			if (!selectedEventDTOs.isEmpty()) {
				facade.getAddonsPanel().getGroupManager()
						.addGroupFromEvents(selectedEventDTOs, false);
			}
		}
		this.dispose();
	}

	@Override
	protected void buttonCancelPerformed() {
		this.dispose();
	}

	@Override
	protected void menuExitPerformed() {
		this.dispose();
	}

	static class CollapsiblePanel extends JPanel {

		private final Component content;
		private final JButton toggleButton;

		CollapsiblePanel(String title, Component content) {
			super(new BorderLayout());
			this.content = content;
			setBorder(BorderFactory.createTitledBorder(
					BorderFactory.createEtchedBorder(), title));

			toggleButton = new JButton("Show master repositories");
			toggleButton.addActionListener(event -> setExpanded(!isExpanded()));
			add(toggleButton, BorderLayout.NORTH);
			add(content, BorderLayout.CENTER);
			setExpanded(false);
		}

		boolean isExpanded() {
			return content.isVisible();
		}

		JButton getToggleButton() {
			return toggleButton;
		}

		private void setExpanded(boolean expanded) {
			content.setVisible(expanded);
			toggleButton.setText(expanded ? "Hide repositories" : "Show repositories");
			int maximumHeight = expanded ? Integer.MAX_VALUE : getPreferredSize().height;
			setMaximumSize(new Dimension(Integer.MAX_VALUE, maximumHeight));
			revalidate();
			repaint();
		}
	}

	static class EventsPanel extends JPanel {

		private final List<EventRepositoryGroup> groups = new ArrayList<EventRepositoryGroup>();

		EventsPanel() {
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		}

		void clearGroups() {
			groups.clear();
			removeAll();
			revalidate();
			repaint();
		}

		void addRepositoryEvents(String repositoryName, List<EventDTO> events) {
			if (events == null || events.isEmpty()) {
				return;
			}

			List<EventDTO> sortedEvents = new ArrayList<EventDTO>(events);
			Collections.sort(sortedEvents);
			EventRepositoryGroup group = new EventRepositoryGroup(repositoryName, sortedEvents);
			int groupIndex = 0;
			while (groupIndex < groups.size()
					&& groups.get(groupIndex).getRepositoryName()
					.compareToIgnoreCase(repositoryName) <= 0) {
				groupIndex++;
			}
			groups.add(groupIndex, group);
			add(group, groupIndex);
			revalidate();
			repaint();
		}

		List<EventRepositoryGroup> getGroups() {
			return Collections.unmodifiableList(groups);
		}

		List<EventDTO> getSelectedEvents() {
			List<EventDTO> selectedEvents = new ArrayList<EventDTO>();
			for (EventRepositoryGroup group : groups) {
				selectedEvents.addAll(group.getSelectedEvents());
			}
			return selectedEvents;
		}
	}

	/**
	 * Implements the logic for collapsible, sorted groups of repo-events.
	 */
	static class EventRepositoryGroup extends JPanel {

		private final String repositoryName;
		private final List<EventDTO> events;
		private final List<JCheckBox> eventCheckBoxes = new ArrayList<JCheckBox>();
		private final JPanel contentPanel = new JPanel();
		private final JButton toggleButton;

		EventRepositoryGroup(String repositoryName, List<EventDTO> events) {
			super(new BorderLayout());
			this.repositoryName = repositoryName;
			this.events = new ArrayList<EventDTO>(events);
			setBorder(BorderFactory.createEtchedBorder());
			setAlignmentX(Component.LEFT_ALIGNMENT);

			toggleButton = new JButton();
			toggleButton.addActionListener(event -> setExpanded(!isExpanded()));
			add(toggleButton, BorderLayout.NORTH);

			contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
			for (EventDTO eventDTO : this.events) {
				JCheckBox checkBox = new JCheckBox(eventDTO.getName());
				checkBox.setAlignmentX(Component.LEFT_ALIGNMENT);
				eventCheckBoxes.add(checkBox);
				contentPanel.add(checkBox);
			}
			add(contentPanel, BorderLayout.CENTER);
			setExpanded(false);
		}

		String getRepositoryName() {
			return repositoryName;
		}

		List<EventDTO> getEvents() {
			return Collections.unmodifiableList(events);
		}

		JButton getToggleButton() {
			return toggleButton;
		}

		//Helper method for unit testing
		JCheckBox getEventCheckBox(int index) {
			return eventCheckBoxes.get(index);
		}

		List<EventDTO> getSelectedEvents() {
			List<EventDTO> selectedEvents = new ArrayList<EventDTO>();
			for (int i = 0; i < eventCheckBoxes.size(); i++) {
				if (eventCheckBoxes.get(i).isSelected()) {
					selectedEvents.add(events.get(i));
				}
			}
			return selectedEvents;
		}

		boolean isExpanded() {
			return contentPanel.isVisible();
		}

		private void setExpanded(boolean expanded) {
			contentPanel.setVisible(expanded);
			toggleButton.setText((expanded ? "Hide " : "Show ") + repositoryName + " - Modsets");
			int maximumHeight = expanded ? Integer.MAX_VALUE : getPreferredSize().height;
			setMaximumSize(new Dimension(Integer.MAX_VALUE, maximumHeight));
			revalidate();
			repaint();
		}
	}
}
